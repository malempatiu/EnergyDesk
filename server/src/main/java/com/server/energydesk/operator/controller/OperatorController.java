package com.server.energydesk.operator.controller;

import com.server.energydesk.operator.dto.OperatorCreateRequestDto;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.service.OperatorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class OperatorController {
    private final OperatorService operatorService;

    public OperatorController(OperatorService operatorService) {
        this.operatorService = operatorService;
    }

    @PostMapping(path = "/operators")
    public ResponseEntity<OperatorDto> createOperator(@Valid @RequestBody OperatorCreateRequestDto dto) {
        var operatorDto = this.operatorService.createOperator(dto);
        return new ResponseEntity<>(operatorDto, HttpStatus.CREATED);
    }
}
