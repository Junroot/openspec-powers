package com.example.catalog.membership;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;

    public MembershipService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    @Transactional
    public MembershipResponse create(MembershipRequest request) {
        return MembershipResponse.from(membershipRepository.save(new Membership(request.rating(), request.reference(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public MembershipResponse get(long id) {
        return MembershipResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> list() {
        return membershipRepository.findAll().stream().map(MembershipResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<Membership> old = membershipRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        membershipRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(72);
    }

    private Membership find(long id) {
        return membershipRepository.findById(id).orElseThrow(() -> new NotFoundException("Membership", id));
    }
}
