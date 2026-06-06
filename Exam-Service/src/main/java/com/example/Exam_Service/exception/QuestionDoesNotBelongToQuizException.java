package com.example.Exam_Service.exception;

public class QuestionDoesNotBelongToQuizException extends RuntimeException {
    public QuestionDoesNotBelongToQuizException(String message) {
        super(message);
    }
}
