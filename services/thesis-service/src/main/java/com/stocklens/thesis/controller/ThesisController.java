package com.stocklens.thesis.controller;

import com.stocklens.thesis.dto.ThesisResponseDto;
import com.stocklens.thesis.service.ThesisService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
public class ThesisController {

    private final ThesisService thesisService;

    public ThesisController(ThesisService thesisService) {
        this.thesisService = thesisService;
    }

    @GetMapping("/api/thesis/{ticker}")
    public ThesisResponseDto thesis(@PathVariable String ticker,
                                     @RequestParam(defaultValue = "false") boolean refresh) {
        return thesisService.getThesis(ticker, refresh);
    }
}
