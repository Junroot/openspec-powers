package com.example.catalog.membership.settings;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipSettingService {

    private final MembershipSettingRepository membershipSettingRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public MembershipSettingService(MembershipSettingRepository membershipSettingRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.membershipSettingRepository = membershipSettingRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public MembershipSettingResponse create(MembershipSettingRequest request) {
        return MembershipSettingResponse.from(membershipSettingRepository.save(new MembershipSetting(request.quantity(), request.amountCents(), request.customerId(), request.active())));
    }

    @Transactional(readOnly = true)
    public MembershipSettingResponse get(long id) {
        return MembershipSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<MembershipSettingResponse> list() {
        return membershipSettingRepository.findAll().stream().map(MembershipSettingResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<MembershipSetting> old = membershipSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        membershipSettingRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(173);
    }

    @Transactional(readOnly = true)
    public MembershipSettingBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new MembershipSettingBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private MembershipSetting find(long id) {
        return membershipSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("MembershipSetting", id));
    }
}
