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

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/sample")
public class SamplePhotoController {

    private final SamplePhotoService samplePhotoService;
    private final PackageService packageService;
    private final PhotographerService photographerService;
    private final DictionaryService dictionaryService;

    @GetMapping("/list")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String style,
                       @RequestParam(required = false) String location,
                       @RequestParam(required = false) Long photographerId,
                       @RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "12") Integer pageSize,
                       Model model) {
        List<SamplePhoto> photos = samplePhotoService.search(keyword, style, location, photographerId, pageNum, pageSize);
        model.addAttribute("photos", photos);
        model.addAttribute("styles", dictionaryService.getAllStyles());
        model.addAttribute("locations", dictionaryService.getAllLocations());
        model.addAttribute("photographers", photographerService.listAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("style", style);
        model.addAttribute("location", location);
        model.addAttribute("photographerId", photographerId);
        model.addAttribute("pageNum", pageNum);
        model.addAttribute("pageSize", pageSize);
        return "sample/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        SamplePhoto photo = samplePhotoService.getById(id);
        model.addAttribute("photo", photo);

        if (photo.getPhotographerId() != null) {
            Photographer photographer = photographerService.getById(photo.getPhotographerId());
            model.addAttribute("photographer", photographer);

            List<Package> packages = packageService.getPackagesByPhotographer(photo.getPhotographerId());
            model.addAttribute("packages", packages);
        }

        List<SamplePhoto> recommendPhotos = samplePhotoService.getRecommendList(6);
        model.addAttribute("recommendPhotos", recommendPhotos);

        return "sample/detail";
    }

    @ResponseBody
    @GetMapping("/api/list")
    public Result<List<SamplePhoto>> listApi(@RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String style,
                                               @RequestParam(required = false) String location,
                                               @RequestParam(required = false) Long photographerId,
                                               @RequestParam(required = false) Integer pageNum,
                                               @RequestParam(required = false) Integer pageSize) {
        List<SamplePhoto> photos = samplePhotoService.search(keyword, style, location, photographerId, pageNum, pageSize);
        return Result.success(photos);
    }

    @ResponseBody
    @GetMapping("/api/detail/{id}")
    public Result<SamplePhoto> detailApi(@PathVariable Long id) {
        SamplePhoto photo = samplePhotoService.getById(id);
        return Result.success(photo);
    }

    @ResponseBody
    @GetMapping("/api/recommend")
    public Result<List<SamplePhoto>> recommend(@RequestParam(defaultValue = "8") Integer limit) {
        List<SamplePhoto> photos = samplePhotoService.getRecommendList(limit);
        return Result.success(photos);
    }

    @ResponseBody
    @PostMapping("/api/like/{id}")
    public Result<Void> like(@PathVariable Long id) {
        samplePhotoService.incrementLikeCount(id);
        return Result.success();
    }
}
