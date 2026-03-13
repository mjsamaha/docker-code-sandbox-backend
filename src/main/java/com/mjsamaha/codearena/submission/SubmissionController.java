package com.mjsamaha.codearena.submission;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submission")
public class SubmissionController {

    private final ISubmissionService submissionService;

    public SubmissionController(ISubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @GetMapping
    public ResponseEntity<List<Submission>> getAllSubmissions(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long problemId,
            @RequestParam(required = false) Submission.SubmissionStatus status) {

        if (userId != null && problemId != null) {
            return ResponseEntity.ok(submissionService.getSubmissionsByUserIdAndProblemId(userId, problemId));
        } else if (userId != null) {
            return ResponseEntity.ok(submissionService.getSubmissionsByUserId(userId));
        } else if (problemId != null) {
            return ResponseEntity.ok(submissionService.getSubmissionsByProblemId(problemId));
        } else if (status != null) {
            return ResponseEntity.ok(submissionService.getSubmissionsByStatus(status));
        }
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Submission> getSubmissionById(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmissionById(id));
    }

    @GetMapping("/users/{userId}/recent")
    public ResponseEntity<List<Submission>> getRecentSubmissionsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(submissionService.getRecentSubmissionsByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<Submission> createSubmission(
            @RequestParam Long userId,
            @RequestParam Long problemId,
            @RequestBody @Valid Submission submission) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(submissionService.createSubmission(userId, problemId, submission));
    }

    @PatchMapping("/{id}/result")
    public ResponseEntity<Submission> updateSubmissionResult(
            @PathVariable Long id,
            @RequestParam Submission.SubmissionStatus status,
            @RequestParam(required = false) Integer runtime) {
        return ResponseEntity.ok(submissionService.updateSubmissionResult(id, status, runtime));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubmission(@PathVariable Long id) {
        submissionService.deleteSubmission(id);
        return ResponseEntity.noContent().build();
    }
}
