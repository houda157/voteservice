package com.voting.voteservice.controller;

import com.voting.voteservice.dto.ResultDto;
import com.voting.voteservice.dto.VoteRequest;
import com.voting.voteservice.service.VoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/votes")
public class VoteController {

    @Autowired
    private VoteService voteService;

    @PostMapping
    public ResponseEntity<ResultDto> castVote(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody VoteRequest request) {
        String token = authHeader.replace("Bearer ", "");
        return ResponseEntity.status(HttpStatus.CREATED).body(voteService.castVote(token, request));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<VoteRequest>> getMyVotes(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return ResponseEntity.ok(voteService.getMyVotes(token));
    }
}
