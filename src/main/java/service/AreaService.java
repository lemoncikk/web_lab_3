package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import model.*;
import repository.AreaDraftRepository;
import repository.AreaVersionRepository;
import repository.UserRepository;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class AreaService {
    private static final Long DRAFT_ID = 1L;

    @Inject
    private Validator validator;

    @Inject
    private AreaVersionRepository areaVersionRepository;

    @Inject
    private UserRepository users;

    @Inject
    private AreaDraftRepository drafts;
    private UserService userService;

    @Transactional
    public List<AreaVersion> allVersions() {
        return areaVersionRepository.findAll();
    }

    @Transactional
    public AreaDraft getDraft() {
        return drafts.find(DRAFT_ID);
    }

    @Transactional
    public void updateDraft(DraftRequest rq, Long userId) {
        requireAdmin(userId);
        Set<ConstraintViolation<DraftRequest>> violations = validator.validate(rq);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        var draft = getDraft();
        if (draft == null) {
            throw new IllegalStateException(String.format("Черновик области (id=%s) не найден", DRAFT_ID));
        }

        if (!rq.getExpectedVersion().equals(draft.getVersion())) {
            throw new DraftConflictException("Draft update conflict", draft.getVersion());
        }

        draft.setOffsetX(rq.getOffsetX());
        draft.setOffsetY(rq.getOffsetY());
        draft.setRotationDeg(rq.getRotationDeg());
        draft.touch(Instant.now(), users.getReference(userId));
    }

    @Transactional
    public void publish(Long expectedVersion, Long userId) {
        requireAdmin(userId);
        var draft = getDraft();
        if (draft == null) {
            throw new IllegalStateException(String.format("Черновик области (id=%s) не найден", DRAFT_ID));
        }

        if (!expectedVersion.equals(draft.getVersion())) {
            throw new DraftConflictException("Draft update conflict", draft.getVersion());
        }
        var shape = areaVersionRepository.findLatest().getBaseShape();
        var version = new AreaVersion(shape, draft.getOffsetX(),
                draft.getOffsetY(),
                draft.getRotationDeg(),
                users.getReference(userId)
        );

        areaVersionRepository.add(version);
    }

    @Transactional
    public DraftView getDraftView() {
        AreaDraft d = drafts.find(DRAFT_ID);
        if (d == null) {
            throw new IllegalStateException(String.format("Черновик области (id=%s) не найден", DRAFT_ID));
        }
        User by = d.getUpdatedBy();
        return new DraftView(d.getOffsetX(), d.getOffsetY(), d.getRotationDeg(),
                d.getVersion(), d.getUpdatedAt(), by == null ? null : by.getUsername());
    }

    @Transactional
    public List<VersionRow> getVersionRows() {
        return areaVersionRepository.findAllWithAuthor().stream()
                .map(v -> new VersionRow(v.getId(), v.getBaseShape(), v.getOffsetX(), v.getOffsetY(),
                        v.getRotationDeg(), v.getPublishedAt(),
                        v.getPublishedBy() == null ? null : v.getPublishedBy().getUsername()))
                .toList();
    }

    @Transactional
    public VersionRow getShape(Long versionId) {
        AreaVersion v = versionId == null
                ? areaVersionRepository.findLatest()
                : areaVersionRepository.find(versionId);
        if (v == null) {
            throw new IllegalStateException("Версия области не найдена");
        }
        return new VersionRow(v.getId(), v.getBaseShape(), v.getOffsetX(), v.getOffsetY(),
                v.getRotationDeg(), v.getPublishedAt(), null);
    }

    private void requireAdmin(Long userId) {
        if (users.getReference(userId).getRole() != Role.ADMIN) {
            throw new SecurityException("Требуется роль ADMIN");
        }
    }
}
