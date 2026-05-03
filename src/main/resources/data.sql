-- Poll 1
INSERT INTO polls (question, options, creator_id, created_at, version) VALUES ('Best programming language?', 'Java,Python,JavaScript', 1, NOW(), 0);

-- Poll 2
INSERT INTO polls (question, options, creator_id, created_at, version) VALUES ('Favourite IDE?', 'IntelliJ IDEA,VS Code,Eclipse', 2, NOW(), 0);

-- Votes on Poll 1 (alice→Python, bob→Java)
INSERT INTO votes (poll_id, user_id, selected_option, voted_at) VALUES (1, 1, 'Python', NOW());
INSERT INTO votes (poll_id, user_id, selected_option, voted_at) VALUES (1, 2, 'Java', NOW());

-- Votes on Poll 2 (alice→IntelliJ)
INSERT INTO votes (poll_id, user_id, selected_option, voted_at) VALUES (2, 1, 'IntelliJ IDEA', NOW());
