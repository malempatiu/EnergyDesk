package com.server.energydesk.operator.controller;

import com.server.energydesk.common.exception.dto.ErrorDto;
import com.server.energydesk.operator.dto.OperatorCreateRequestDto;
import com.server.energydesk.operator.dto.OperatorDto;
import com.server.energydesk.operator.dto.OperatorsDto;
import com.server.energydesk.operator.service.OperatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/{version}/operators")
@Tag(
    name = "Operators",
    description = "Operations for managing network operators"
)
public class OperatorController {
    private final OperatorService operatorService;

    public OperatorController(OperatorService operatorService) {
        this.operatorService = operatorService;
    }

    @PostMapping(version = "v1")
    @Operation(
        summary = "Register a new operator",
        description = "Creates a new network operator using the supplied company and contact information."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Operator successfully created",
                    content = @Content(
                            schema = @Schema(implementation = OperatorDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or validation failure",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "An operator with conflicting information already exists",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    public ResponseEntity<OperatorDto> createOperator(@Valid @RequestBody OperatorCreateRequestDto dto) {
        var operatorDto = this.operatorService.createOperator(dto);
        return new ResponseEntity<>(operatorDto, HttpStatus.CREATED);
    }

    @GetMapping(version = "v1")
    @Operation(
            summary = "Get all operators",
            description = "Returns a paginated list of registered network operators."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Operators successfully retrieved",
                    content = @Content(
                            schema = @Schema(implementation = OperatorsDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data or validation failure",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorDto.class)
                    )
            )
    })
    public ResponseEntity<OperatorsDto> getOperators(
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(value = "page", required = false) Integer page,
            @Parameter(description = "Number of operators per page. Maximum 100.", example = "10")
            @RequestParam(value = "size", required = false)  Integer size
    ) {
        var  operatorsDto = this.operatorService.getOperators(page, size);
        return new ResponseEntity<>(operatorsDto, HttpStatus.OK);
    }
}
