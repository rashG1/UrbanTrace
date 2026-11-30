package org.freebyzone.urbantrace.controller;


import org.freebyzone.urbantrace.dto.request.StemRequest;
import org.freebyzone.urbantrace.dto.response.StemPresenceResponse;
import org.freebyzone.urbantrace.dto.response.StemResponse;
import org.freebyzone.urbantrace.service.StemControllerService;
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