package ru.dontu.autoglass.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.dontu.autoglass.service.*;

@Controller
@RequestMapping("/catalog")
public class CatalogController {
    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private final GlassCatalogService service;
    private final CatalogExcelReport excelReport;

    public CatalogController(GlassCatalogService service, CatalogExcelReport excelReport) {
        this.service = service;
        this.excelReport = excelReport;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("cards", service.search(q));
        model.addAttribute("query", q);
        return "catalog/list";
    }

    @GetMapping(value = "/report.xlsx", produces = XLSX)
    public ResponseEntity<byte[]> downloadReport(@RequestParam(defaultValue = "") String q) throws IOException {
        byte[] bytes = excelReport.create(service.reportRows(q));
        String attachment = ContentDisposition.attachment()
            .filename("Перечень карточек автостёкол.xlsx", StandardCharsets.UTF_8)
            .build().toString();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, attachment)
            .cacheControl(CacheControl.noStore())
            .body(bytes);
    }

    @GetMapping("/new")
    public String add(Model model) {
        model.addAttribute("form", new GlassForm());
        return showForm(model, null);
    }

    @GetMapping("/{id}")
    public String card(@PathVariable long id,
                       @RequestParam(defaultValue = "false") boolean confirmDelete, Model model) {
        model.addAttribute("card", service.find(id));
        model.addAttribute("confirmDelete", confirmDelete);
        return "catalog/detail";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        GlassView card = service.find(id);
        model.addAttribute("form", GlassForm.from(card));
        return showForm(model, card);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") GlassForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        if (!binding.hasErrors()) {
            try {
                service.create(form);
                return saved(redirect);
            } catch (InvalidCard e) {
                attachErrors(binding, e);
            }
        }
        return showForm(model, null);
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute("form") GlassForm form, BindingResult binding,
                         Model model, RedirectAttributes redirect) {
        GlassView existing = service.find(id);
        if (!binding.hasErrors()) {
            try {
                service.update(id, form);
                return saved(redirect);
            } catch (InvalidCard e) {
                attachErrors(binding, e);
            }
        }
        return showForm(model, existing);
    }

    @PostMapping("/{id}/publish")
    public String publish(@PathVariable long id, RedirectAttributes redirect) {
        service.visibility(id, true);
        redirect.addFlashAttribute("message", "Карточка опубликована.");
        return "redirect:/catalog";
    }

    @PostMapping("/{id}/hide")
    public String hide(@PathVariable long id, RedirectAttributes redirect) {
        service.visibility(id, false);
        redirect.addFlashAttribute("message", "Карточка снята с публикации.");
        return "redirect:/catalog";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, @RequestParam(defaultValue = "false") boolean fromList,
                         @RequestParam(defaultValue = "") String q, RedirectAttributes redirect) {
        if (fromList && !q.isBlank()) {
            redirect.addAttribute("q", q);
        }
        try {
            service.delete(id);
        } catch (CatalogProblem problem) {
            if (problem.status() != HttpStatus.CONFLICT) {
                throw problem;
            }
            redirect.addFlashAttribute("error", problem.getMessage());
            return fromList ? "redirect:/catalog" : "redirect:/catalog/" + id;
        }
        redirect.addFlashAttribute("message", "Карточка удалена.");
        return "redirect:/catalog";
    }

    @ExceptionHandler(CatalogProblem.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String missing(CatalogProblem problem, Model model) {
        model.addAttribute("message", problem.getMessage());
        return "error/404";
    }

    private String showForm(Model model, GlassView existing) {
        model.addAttribute("existing", existing);
        model.addAttribute("references", service.references());
        return "catalog/form";
    }

    private String saved(RedirectAttributes redirect) {
        redirect.addFlashAttribute("message", "Карточка сохранена.");
        return "redirect:/catalog";
    }

    private void attachErrors(BindingResult binding, InvalidCard e) {
        e.errors().forEach((field, message) -> binding.rejectValue(field, "catalog", message));
    }
}
