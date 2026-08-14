package com.baozi.baozi_store.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** centraliza o tratamento de erros e garante os codigos HTTP corretos */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> tratarNaoEncontrado(ResourceNotFoundException ex, HttpServletRequest req) {
        ApiError corpo = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                "Nao encontrado",
                ex.getMessage(),
                req.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(corpo);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> tratarNaoAutorizado(UnauthorizedException ex, HttpServletRequest req) {
        ApiError corpo = new ApiError(
                HttpStatus.UNAUTHORIZED.value(),
                "Nao autorizado",
                ex.getMessage(),
                req.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(corpo);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> tratarRegraDeNegocio(BusinessException ex, HttpServletRequest req) {
        ApiError corpo = new ApiError(
                HttpStatus.CONFLICT.value(),
                "Conflito de regra de negocio",
                ex.getMessage(),
                req.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> tratarValidacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campos = new HashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            campos.put(erro.getField(), erro.getDefaultMessage());
        }
        ApiError corpo = new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Requisicao invalida",
                "Um ou mais campos estao invalidos",
                req.getRequestURI(),
                campos);
        return ResponseEntity.badRequest().body(corpo);
    }
}