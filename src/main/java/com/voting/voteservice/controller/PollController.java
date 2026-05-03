package com.voting.voteservice.controller;

import com.voting.voteservice.dto.PollDto;
import com.voting.voteservice.dto.PollRequest;
import com.voting.voteservice.service.VoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *
 */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/polls")
public class PollController {

    @Autowired
    private VoteService voteService;

    @PostMapping
    public ResponseEntity<PollDto> createPoll(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody PollRequest request) {
        String token = authHeader.replace("Bearer ", "");
        return ResponseEntity.status(HttpStatus.CREATED).body(voteService.createPoll(token, request));
    }

    @GetMapping
    public ResponseEntity<List<PollDto>> getAllPolls() {
        return ResponseEntity.ok(voteService.getAllPolls());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PollDto> getPollById(@PathVariable Long id) {
        return ResponseEntity.ok(voteService.getPollById(id));
    }
}
