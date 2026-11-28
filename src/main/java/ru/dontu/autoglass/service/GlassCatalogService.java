package ru.dontu.autoglass.service;

import java.util.*;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dontu.autoglass.model.*;
import ru.dontu.autoglass.repository.*;

@Service
@Transactional(readOnly = true)
public class GlassCatalogService {
    private final GlassRepository glasses;
    private final SupplierRepository suppliers;
    private final CarModelRepository models;

    public GlassCatalogService(GlassRepository glasses, SupplierRepository suppliers,
                               CarModelRepository models) {
        this.glasses = glasses;
        this.suppliers = suppliers;
        this.models = models;
    }

    public List<GlassView> search(String query) {
        String search = clean(query);
        return glasses
            .findByNameContainingIgnoreCaseOrEuroCodeContainingIgnoreCaseOrderById(search, search, GlassCard.class)
            .stream().map(GlassView::from).toList();
    }

    public List<CatalogReportRow> reportRows(String query) {
        String search = clean(query);
        return glasses.findByNameContainingIgnoreCaseOrEuroCodeContainingIgnoreCaseOrderById(
            search, search, CatalogReportRow.class);
    }

    public GlassView find(long id) {
        return GlassView.from(glasses.findById(id).orElseThrow(this::missing));
    }

    public CatalogReferences references() {
        return new CatalogReferences(
            suppliers.findAll(Sort.by("name")).stream()
                .map(s -> new CatalogReferences.Option(s.getId(), s.getName())).toList(),
            models.findAll(Sort.by("make", "model")).stream()
                .map(m -> new CatalogReferences.Option(m.getId(), m.label())).toList());
    }

    @Transactional
    public GlassView create(GlassForm form) {
        return save(new GlassCard(), form);
    }

    @Transactional
    public GlassView update(long id, GlassForm form) {
        return save(locked(id), form);
    }

    @Transactional
    public GlassView visibility(long id, boolean published) {
        GlassCard card = locked(id);
        card.setPublished(published);
        return GlassView.from(card);
    }

    @Transactional
    public void delete(long id) {
        GlassCard card = locked(id);
        if (glasses.isInOrder(id)) {
            throw referenced();
        }
        if (card.isPublished()) {
            throw new CatalogProblem(HttpStatus.CONFLICT,
                "Снимите карточку с публикации перед удалением.");
        }
        try {
            glasses.delete(card);
            glasses.flush();
        } catch (DataIntegrityViolationException e) {
            if (hasConstraint(e, "fk_order_items_glass")) {
                throw referenced();
            }
            throw e;
        }
    }

    private GlassView save(GlassCard card, GlassForm form) {
        String euroCode = clean(form.getEuroCode()).toUpperCase(Locale.ROOT);
        if (euroCode.length() > 40) {
            throw new InvalidCard(Map.of("euroCode", "Еврокод должен содержать до 40 символов."));
        }
        Map<String, String> errors = new LinkedHashMap<>();
        glasses.findByEuroCode(euroCode)
            .filter(existing -> !existing.getId().equals(card.getId()))
            .ifPresent(existing -> errors.put("euroCode", "Еврокод занят другой карточкой."));

        Supplier supplier = suppliers.findById(form.getSupplierId()).orElse(null);
        if (supplier == null) {
            errors.put("supplierId", "Выберите поставщика из справочника.");
        }

        Set<Long> ids = new LinkedHashSet<>(form.getModelIds());
        List<CarModel> fitment = models.findAllById(ids);
        if (fitment.size() != ids.size()) {
            errors.put("modelIds", "Выберите совместимые модели из справочника.");
        }
        if (!errors.isEmpty()) {
            throw new InvalidCard(errors);
        }

        card.edit(euroCode, clean(form.getName()), clean(form.getManufacturer()),
            clean(form.getGlassType()), clean(form.getLocation()), clean(form.getConfiguration()),
            form.getPrice(), clean(form.getPhotoUrl()), supplier, new LinkedHashSet<>(fitment));
        try {
            return GlassView.from(glasses.saveAndFlush(card));
        } catch (DataIntegrityViolationException e) {
            if (hasConstraint(e, "uq_glass_cards_euro_code")) {
                throw new InvalidCard(Map.of("euroCode", "Еврокод занят другой карточкой."));
            }
            throw e;
        }
    }

    private GlassCard locked(long id) {
        return glasses.findForUpdate(id).orElseThrow(this::missing);
    }

    private CatalogProblem missing() {
        return new CatalogProblem(HttpStatus.NOT_FOUND, "Карточка не найдена.");
    }

    private CatalogProblem referenced() {
        return new CatalogProblem(HttpStatus.CONFLICT,
            "Карточка связана с заказом. Удаление недоступно.");
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static boolean hasConstraint(Throwable error, String constraint) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                && constraint.equals(violation.getConstraintName())) {
                return true;
            }
        }
        return false;
    }
}
