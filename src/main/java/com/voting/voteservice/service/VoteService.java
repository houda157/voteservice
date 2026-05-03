package com.voting.voteservice.service;

import com.voting.voteservice.dto.*;
import com.voting.voteservice.model.Poll;
import com.voting.voteservice.model.Vote;
import com.voting.voteservice.repository.PollRepository;
import com.voting.voteservice.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VoteService {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${services.auth-url}")
    private String authUrl;

    @Value("${services.aggregation-url}")
    private String aggregationUrl;

    // ===== Auth =====

    public UserDto validateToken(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<UserDto> response = restTemplate.exchange(
                authUrl + "/auth/validate",
                HttpMethod.GET,
                entity,
                UserDto.class
        );
        return response.getBody();
    }

    // ===== Polls =====

    public PollDto createPoll(String token, PollRequest request) {
        UserDto user = validateToken(token);

        Poll poll = new Poll();
        poll.setQuestion(request.getQuestion());
        poll.setOptions(String.join(",", request.getOptions()));
        poll.setCreatorId(user.getId());

        Poll saved = pollRepository.save(poll);
        return toPollDto(saved);
    }

    public List<PollDto> getAllPolls() {
        return pollRepository.findAll().stream()
                .map(this::toPollDto)
                .collect(Collectors.toList());
    }

    public PollDto getPollById(Long id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Poll not found"));
        return toPollDto(poll);
    }

    // ===== Votes =====

    public ResultDto castVote(String token, VoteRequest request) {
        // 1. Validate user via Auth Service
        UserDto user = validateToken(token);

        // 2. Find poll
        Poll poll = pollRepository.findById(request.getPollId())
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        // 3. Validate option
        List<String> validOptions = Arrays.asList(poll.getOptions().split(","));
        if (!validOptions.contains(request.getSelectedOption())) {
            throw new RuntimeException("Invalid option: " + request.getSelectedOption());
        }

        // 4. Check double vote
        if (voteRepository.findByUserIdAndPollId(user.getId(), poll.getId()).isPresent()) {
            throw new RuntimeException("User already voted on this poll");
        }

        // 5. Save with optimistic locking retry
        Vote vote = new Vote();
        vote.setPollId(poll.getId());
        vote.setUserId(user.getId());
        vote.setSelectedOption(request.getSelectedOption());

        int retries = 3;
        while (retries > 0) {
            try {
                voteRepository.save(vote);
                pollRepository.save(poll); // version check
                break;
            } catch (ObjectOptimisticLockingFailureException e) {
                retries--;
                if (retries == 0) {
                    throw new RuntimeException("Too many concurrent votes, please retry");
                }
                poll = pollRepository.findById(request.getPollId()).get();
            }
        }

        // 6. Notify Aggregation Service
        try {
            restTemplate.postForObject(
                    aggregationUrl + "/results/update",
                    new UpdateResultRequest(poll.getId(), request.getSelectedOption()),
                    ResultDto.class
            );
        } catch (Exception e) {
            System.err.println("Aggregation notification failed: " + e.getMessage());
        }

        // 7. Return results
        try {
            return restTemplate.getForObject(
                    aggregationUrl + "/results/" + poll.getId(),
                    ResultDto.class
            );
        } catch (Exception e) {
            ResultDto fallback = new ResultDto();
            fallback.setPollId(poll.getId());
            return fallback;
        }
    }

    public List<VoteRequest> getMyVotes(String token) {
        UserDto user = validateToken(token);
        return voteRepository.findByUserId(user.getId()).stream()
                .map(v -> {
                    VoteRequest vr = new VoteRequest();
                    vr.setPollId(v.getPollId());
                    vr.setSelectedOption(v.getSelectedOption());
                    return vr;
                })
                .collect(Collectors.toList());
    }

    // ===== Helper =====

    private PollDto toPollDto(Poll poll) {
        PollDto dto = new PollDto();
        dto.setId(poll.getId());
        dto.setQuestion(poll.getQuestion());
        dto.setOptions(Arrays.asList(poll.getOptions().split(",")));
        dto.setCreatorId(poll.getCreatorId());
        dto.setCreatedAt(poll.getCreatedAt());
        dto.setClosesAt(poll.getClosesAt());
        return dto;
    }
}
