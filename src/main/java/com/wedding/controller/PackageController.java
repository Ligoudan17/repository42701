package com.wedding.controller;

import com.wedding.common.Result;
import com.wedding.dto.PackageQueryDTO;
import com.wedding.dto.PageResult;
import com.wedding.entity.Package;
import com.wedding.service.DictionaryService;
import com.wedding.service.PackageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/package")
public class PackageController {

    private final PackageService packageService;
    private final DictionaryService dictionaryService;

    @GetMapping("/list")
    public String list(PackageQueryDTO queryDTO, Model model) {
        PageResult<Package> pageResult = packageService.queryPackages(queryDTO);

        model.addAttribute("packages", pageResult.getList());
        model.addAttribute("total", pageResult.getTotal());
        model.addAttribute("pageNum", pageResult.getPageNum());
        model.addAttribute("pageSize", pageResult.getPageSize());
        model.addAttribute("pages", pageResult.getPages());

        model.addAttribute("styles", dictionaryService.getAllStyles());
        model.addAttribute("locations", dictionaryService.getAllLocations());
        model.addAttribute("query", queryDTO);

        return "package/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Map<String, Object> packageDetail = packageService.getPackageDetail(id);
        model.addAttribute("pkg", packageDetail);

        List<Package> recommendPackages = packageService.getRecommendPackages(null, 4);
        model.addAttribute("recommendPackages", recommendPackages);

        return "package/detail";
    }

    @ResponseBody
    @GetMapping("/api/list")
    public Result<PageResult<Package>> listApi(PackageQueryDTO queryDTO) {
        PageResult<Package> pageResult = packageService.queryPackages(queryDTO);
        return Result.success(pageResult, pageResult.getTotal());
    }

    @ResponseBody
    @GetMapping("/api/detail/{id}")
    public Result<Map<String, Object>> detailApi(@PathVariable Long id) {
        Map<String, Object> packageDetail = packageService.getPackageDetail(id);
        return Result.success(packageDetail);
    }

    @ResponseBody
    @GetMapping("/api/recommend")
    public Result<List<Package>> recommend(@RequestParam(required = false) Long userId,
                                            @RequestParam(defaultValue = "6") Integer limit) {
        List<Package> packages = packageService.getRecommendPackages(userId, limit);
        return Result.success(packages);
    }

    @ResponseBody
    @GetMapping("/api/hot")
    public Result<List<Package>> hot(@RequestParam(defaultValue = "8") Integer limit) {
        List<Package> packages = packageService.getHotPackages(limit);
        return Result.success(packages);
    }
}
