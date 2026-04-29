package com.voting.voteservice.dto;

public class UpdateResultRequest {
    private Long pollId;
    private String option;

    public UpdateResultRequest() {}
    public UpdateResultRequest(Long pollId, String option) { this.pollId = pollId; this.option = option; }

    public Long getPollId() { return pollId; }
    public void setPollId(Long pollId) { this.pollId = pollId; }
    public String getOption() { return option; }
    public void setOption(String option) { this.option = option; }
}
