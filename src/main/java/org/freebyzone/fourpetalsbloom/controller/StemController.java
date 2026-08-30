package org.freebyzone.fourpetalsbloom.controller;


import org.freebyzone.fourpetalsbloom.dto.request.StemRequest;
import org.freebyzone.fourpetalsbloom.dto.response.StemPresenceResponse;
import org.freebyzone.fourpetalsbloom.dto.response.StemResponse;
import org.freebyzone.fourpetalsbloom.service.StemControllerService;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/stems")
public class StemController {
    private final StemControllerService stemControllerService;
    public StemController(StemControllerService stemControllerService) {
        this.stemControllerService = stemControllerService;
    }

    @PostMapping("/create")

    public StemResponse createStem(@RequestBody StemRequest stemRequest) {
        return stemControllerService.createStem(stemRequest);
    }


    @GetMapping("/{stemId}/status")
    public StemResponse getStemStatus(@PathVariable String stemId) {
        return new StemResponse(stemId, stemControllerService.getStemStatus(stemId).toString());
    }

    @GetMapping("/{stemId}/flowers/presence")
    public StemPresenceResponse getFlowerPresence(@PathVariable String stemId) {
        return stemControllerService.getFlowerPresence(stemId);
    }
}