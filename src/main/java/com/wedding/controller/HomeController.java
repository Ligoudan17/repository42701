package com.wedding.controller;

import com.wedding.common.Result;
import com.wedding.entity.Package;
import com.wedding.entity.Photographer;
import com.wedding.entity.SamplePhoto;
import com.wedding.service.DictionaryService;
import com.wedding.service.PackageService;
import com.wedding.service.PhotographerService;
import com.wedding.service.SamplePhotoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PackageService packageService;
    private final PhotographerService photographerService;
    private final SamplePhotoService samplePhotoService;
    private final DictionaryService dictionaryService;

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        List<Package> recommendPackages = packageService.getHotPackages(8);
        List<Photographer> recommendPhotographers = photographerService.getRecommendList(6);
        List<SamplePhoto> recommendPhotos = samplePhotoService.getRecommendList(12);

        model.addAttribute("recommendPackages", recommendPackages);
        model.addAttribute("recommendPhotographers", recommendPhotographers);
        model.addAttribute("recommendPhotos", recommendPhotos);
        model.addAttribute("styles", dictionaryService.getAllStyles());
        model.addAttribute("locations", dictionaryService.getAllLocations());

        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @ResponseBody
    @GetMapping("/api/home/data")
    public Result<Map<String, Object>> getHomeData() {
        Map<String, Object> data = new HashMap<>();
        data.put("recommendPackages", packageService.getHotPackages(8));
        data.put("recommendPhotographers", photographerService.getRecommendList(6));
        data.put("recommendPhotos", samplePhotoService.getRecommendList(12));
        data.put("styles", dictionaryService.getAllStyles());
        data.put("locations", dictionaryService.getAllLocations());
        return Result.success(data);
    }
}
