package com.example.catalog.membership.history;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembershipEventService {

    private final MembershipEventRepository membershipEventRepository;

    public MembershipEventService(MembershipEventRepository membershipEventRepository) {
        this.membershipEventRepository = membershipEventRepository;
    }

    @Transactional
    public MembershipEventResponse create(MembershipEventRequest request) {
        return MembershipEventResponse.from(membershipEventRepository.save(new MembershipEvent(request.title(), request.points(), request.quantity(), request.channel(), request.reason())));
    }

    @Transactional(readOnly = true)
    public MembershipEventResponse get(long id) {
        return MembershipEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<MembershipEventResponse> list() {
        return membershipEventRepository.findAll().stream().map(MembershipEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return membershipEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(MembershipEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) membershipEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public MembershipEventResponse recordEvent(String payload) {
        return MembershipEventResponse.from(membershipEventRepository.save(MembershipEvent.fromEvent(payload)));
    }

    private MembershipEvent find(long id) {
        return membershipEventRepository.findById(id).orElseThrow(() -> new NotFoundException("MembershipEvent", id));
    }
}
