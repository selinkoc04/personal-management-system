package com.pms.web.controller;

import com.pms.config.PmsProperties;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Tüm Thymeleaf controller'ları için ortak model verileri ve hata yönetimi.
 * Sadece web controller paketine uygulanır; REST API'nin kendi hata yöneticisi vardır.
 */
@ControllerAdvice(basePackages = "com.pms.web.controller")
public class GlobalControllerAdvice {

    private final PmsProperties properties;

    public GlobalControllerAdvice(PmsProperties properties) {
        this.properties = properties;
    }

    @ModelAttribute("companyName")
    public String companyName() {
        return properties.companyName();
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    /** Sayfalama bağlantıları için: mevcut URL'nin "page" parametresi çıkarılmış hali. */
    @ModelAttribute("pageBaseUrl")
    public String pageBaseUrl(HttpServletRequest request) {
        return UriComponentsBuilder.fromPath(request.getRequestURI())
                .query(request.getQueryString())
                .replaceQueryParam("page")
                .build(true)
                .toUriString();
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NotFoundException ex, Model model) {
        model.addAttribute("errorDetail", ex.getMessage());
        return "error/404";
    }

    /**
     * Form dışı işlemlerde (silme, pasif yapma vb.) oluşan iş kuralı hatalarında
     * kullanıcıyı geldiği sayfaya geri gönderir ve hatayı mesaj olarak gösterir.
     */
    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException ex, HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", ex.getMessage());
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/");
    }
}
