package com.server.energydesk.operator.controller;

import com.server.energydesk.operator.dto.OperatorCreateRequestDto;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.dto.OperatorsDto;
import com.server.energydesk.operator.service.OperatorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/{version}/operators")
public class OperatorController {
    private final OperatorService operatorService;

    public OperatorController(OperatorService operatorService) {
        this.operatorService = operatorService;
    }

    @PostMapping(version = "v1")
    public ResponseEntity<OperatorDto> createOperator(@Valid @RequestBody OperatorCreateRequestDto dto) {
        var operatorDto = this.operatorService.createOperator(dto);
        return new ResponseEntity<>(operatorDto, HttpStatus.CREATED);
    }

    @GetMapping(version = "v1")
    public ResponseEntity<OperatorsDto> getOperators(@RequestParam("page") Integer page, @RequestParam("size")  Integer size) {
        var  operatorsDto = this.operatorService.getOperators(
                page == null || page < 0 ? 0 : page,
                size == null || size < 0 ? 2 : size
        );
        return new ResponseEntity<>(operatorsDto, HttpStatus.OK);
    }
}
