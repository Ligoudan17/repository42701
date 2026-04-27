package com.wedding.controller;

import com.wedding.common.Result;
import com.wedding.entity.Package;
import com.wedding.entity.Photographer;
import com.wedding.service.DictionaryService;
import com.wedding.service.PackageService;
import com.wedding.service.PhotographerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/photographer")
public class PhotographerController {

    private final PhotographerService photographerService;
    private final PackageService packageService;
    private final DictionaryService dictionaryService;

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String location,
                       @RequestParam(required = false) String style,
                       Model model) {
        List<Photographer> photographers = photographerService.search(keyword, location, style, null);
        model.addAttribute("photographers", photographers);
        model.addAttribute("styles", dictionaryService.getAllStyles());
        model.addAttribute("locations", dictionaryService.getAllLocations());
        model.addAttribute("keyword", keyword);
        model.addAttribute("location", location);
        model.addAttribute("style", style);
        return "photographer/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Photographer photographer = photographerService.getById(id);
        List<Package> packages = packageService.getPackagesByPhotographer(id);

        model.addAttribute("photographer", photographer);
        model.addAttribute("packages", packages);

        List<Photographer> recommendPhotographers = photographerService.getRecommendList(4);
        model.addAttribute("recommendPhotographers", recommendPhotographers);

        return "photographer/detail";
    }

    @ResponseBody
    @GetMapping("/api/list")
    public Result<List<Photographer>> listApi(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String location,
                                                @RequestParam(required = false) String style,
                                                @RequestParam(required = false) Integer limit) {
        List<Photographer> photographers = photographerService.search(keyword, location, style, limit);
        return Result.success(photographers);
    }

    @ResponseBody
    @GetMapping("/api/detail/{id}")
    public Result<Photographer> detailApi(@PathVariable Long id) {
        Photographer photographer = photographerService.getById(id);
        return Result.success(photographer);
    }

    @ResponseBody
    @GetMapping("/api/recommend")
    public Result<List<Photographer>> recommend(@RequestParam(defaultValue = "6") Integer limit) {
        List<Photographer> photographers = photographerService.getRecommendList(limit);
        return Result.success(photographers);
    }
}
