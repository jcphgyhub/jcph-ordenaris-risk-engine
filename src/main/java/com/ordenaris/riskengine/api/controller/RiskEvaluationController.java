package com.ordenaris.riskengine.api.controller;



import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ordenaris.riskengine.api.dto.request.EvaluationRequestDto;
import com.ordenaris.riskengine.api.dto.response.EvaluationResponseDto;
import com.ordenaris.riskengine.api.mapper.EvaluationMapper;
import com.ordenaris.riskengine.application.handler.RiskEvaluationHandler;
import com.ordenaris.riskengine.domain.model.EvaluationRequest;
import com.ordenaris.riskengine.domain.result.EvaluationResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/risk-evaluations")
@Tag(name = "Risk Evaluation", description = "API para evaluar riesgo crediticio empresarial")
public class RiskEvaluationController {

    private final RiskEvaluationHandler riskEvaluationHandler;

    public RiskEvaluationController(RiskEvaluationHandler riskEvaluationHandler) {
        this.riskEvaluationHandler = Objects.requireNonNull(
                riskEvaluationHandler,
                "riskEvaluationHandler es obligatorio"
        );
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Verifica que el controlador este operativo")
    public ResponseEntity<String> healt() {
        return ResponseEntity.ok("RiskEvaluationController health Ok");
    }

    @PostMapping
    @Operation(
            summary = "Evaluar riesgo crediticio",
            description = "Ejecuta el motor de evaluación de riesgo para una empresa"
    )
    public ResponseEntity<EvaluationResponseDto> evaluar(
            @Valid @RequestBody EvaluationRequestDto requestDto
    ) {
        EvaluationRequest request = EvaluationMapper.toDomain(requestDto);
        EvaluationResult result = riskEvaluationHandler.handle(request);
        EvaluationResponseDto response = EvaluationMapper.toResponse(result);

        return ResponseEntity.ok(response);
    }
}

/*

  http://localhost:9096/swagger-ui/index.html
  http://localhost:9096/swagger-ui.html
*/