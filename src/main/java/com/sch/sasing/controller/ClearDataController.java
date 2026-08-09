package com.sch.sasing.controller;
import com.sch.sasing.service.ClearDataService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clear-data")
public class ClearDataController {

    private final ClearDataService clearDataService;

    public ClearDataController(ClearDataService clearDataService) {
        this.clearDataService = clearDataService;
    }

    @DeleteMapping
    public void clearAll() {
        clearDataService.clearDatabase();
    }
}