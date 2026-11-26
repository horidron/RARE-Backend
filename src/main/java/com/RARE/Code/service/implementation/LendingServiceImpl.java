package com.RARE.Code.service.implementation;

import com.RARE.Code.dto.request.LendingCreateRequest;
import com.RARE.Code.dto.response.DashboardResponse;
import com.RARE.Code.dto.response.LendingResponse;
import com.RARE.Code.entity.LendingRequest;
import com.RARE.Code.entity.LoanStatus;
import com.RARE.Code.entity.Resource;
import com.RARE.Code.entity.ResourceStatus;
import com.RARE.Code.entity.Role;
import com.RARE.Code.entity.Users;
import com.RARE.Code.exception.ApiException;
import com.RARE.Code.repository.LendingRequestRepository;
import com.RARE.Code.repository.ResourceRepository;
import com.RARE.Code.repository.UserRepository;
import com.RARE.Code.security.AppUserDetails;
import com.RARE.Code.security.CurrentUser;
import com.RARE.Code.service.LendingService;
import com.RARE.Code.service.ResourceService;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class LendingServiceImpl implements LendingService {
    private final LendingRequestRepository lendingRequestRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;
    private final CurrentUser currentUser;
    private final ResourceService resourceService;

    public LendingServiceImpl(LendingRequestRepository lendingRequestRepository,
                              ResourceRepository resourceRepository,
                              UserRepository userRepository,
                              MongoTemplate mongoTemplate,
                              CurrentUser currentUser,
                              ResourceService resourceService) {
        this.lendingRequestRepository = lendingRequestRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
        this.currentUser = currentUser;
        this.resourceService = resourceService;
    }

    @Override
    public LendingResponse create(LendingCreateRequest request) {
        AppUserDetails member = currentUser.require();
        if (member.getRole() != Role.MEMBER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only members can request resources");
        }
        Resource resource = resourceRepository.findById(request.getResourceId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resource not found"));
        if (resource.getAvailableQuantity() < request.getQuantity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Requested quantity is not available");
        }
        LendingRequest lendingRequest = new LendingRequest();
        lendingRequest.setId(UUID.randomUUID());
        lendingRequest.setUserId(member.getId());
        lendingRequest.setResourceId(resource.getId());
        lendingRequest.setQuantity(request.getQuantity());
        lendingRequest.setRequestedAt(Instant.now());
        lendingRequest.setStatus(LoanStatus.PENDING);
        return toResponse(lendingRequestRepository.save(lendingRequest));
    }

    @Override
    public List<LendingResponse> mine() {
        AppUserDetails member = currentUser.require();
        return lendingRequestRepository.findByUserIdOrderByRequestedAtDesc(member.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public LendingResponse approve(UUID requestId) {
        AppUserDetails admin = currentUser.require();
        LendingRequest lendingRequest = requirePending(requestId);
        Query query = new Query(Criteria.where("_id").is(lendingRequest.getResourceId())
                .and("availableQuantity").gte(lendingRequest.getQuantity()));
        Update update = new Update().inc("availableQuantity", -lendingRequest.getQuantity());
        Resource updated = mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Resource.class
        );
        if (updated == null) {
            throw new ApiException(HttpStatus.CONFLICT, "Not enough available quantity to approve this request");
        }
        updated.setStatus(updated.getAvailableQuantity() > 0 ? ResourceStatus.AVAILABLE : ResourceStatus.UNAVAILABLE);
        resourceRepository.save(updated);
        LendingRequest decided = decide(requestId, LoanStatus.APPROVED, admin.getId());
        if (decided == null) {
            restoreQuantity(updated.getId(), lendingRequest.getQuantity());
            throw new ApiException(HttpStatus.CONFLICT, "This request has already been decided");
        }
        return toResponse(decided);
    }

    @Override
    public LendingResponse reject(UUID requestId) {
        AppUserDetails admin = currentUser.require();
        requirePending(requestId);
        LendingRequest decided = decide(requestId, LoanStatus.REJECTED, admin.getId());
        if (decided == null) {
            throw new ApiException(HttpStatus.CONFLICT, "This request has already been decided");
        }
        return toResponse(decided);
    }

    @Override
    public LendingResponse returnResource(UUID requestId) {
        AppUserDetails actor = currentUser.require();
        LendingRequest lendingRequest = lendingRequestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Lending request not found"));
        if (lendingRequest.getStatus() != LoanStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only issued resources can be returned");
        }
        if (!lendingRequest.getUserId().equals(actor.getId()) && actor.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only return your own loans");
        }
        Resource updated = mongoTemplate.findAndModify(
                new Query(Criteria.where("_id").is(lendingRequest.getResourceId())),
                new Update().inc("availableQuantity", lendingRequest.getQuantity()),
                FindAndModifyOptions.options().returnNew(true),
                Resource.class
        );
        if (updated == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Resource not found");
        }
        if (updated.getAvailableQuantity() > updated.getQuantity()) {
            updated.setAvailableQuantity(updated.getQuantity());
        }
        updated.setStatus(updated.getAvailableQuantity() > 0 ? ResourceStatus.AVAILABLE : ResourceStatus.UNAVAILABLE);
        resourceRepository.save(updated);
        LendingRequest returned = mongoTemplate.findAndModify(
                new Query(Criteria.where("_id").is(requestId).and("status").is(LoanStatus.APPROVED)),
                new Update().set("status", LoanStatus.RETURNED).set("returnedAt", Instant.now()),
                FindAndModifyOptions.options().returnNew(true),
                LendingRequest.class
        );
        if (returned == null) {
            mongoTemplate.updateFirst(
                    new Query(Criteria.where("_id").is(updated.getId())),
                    new Update().inc("availableQuantity", -lendingRequest.getQuantity()),
                    Resource.class
            );
            throw new ApiException(HttpStatus.CONFLICT, "Only issued resources can be returned");
        }
        return toResponse(returned);
    }

    @Override
    public DashboardResponse dashboard() {
        DashboardResponse response = new DashboardResponse();
        response.setTotalResources(resourceService.count());
        response.setAvailableResources(resourceService.countAvailable());
        response.setAvailableUnits(resourceService.availableUnits());
        response.setPendingRequests(lendingRequestRepository.countByStatus(LoanStatus.PENDING));
        response.setPending(lendingRequestRepository.findByStatusOrderByRequestedAtDesc(LoanStatus.PENDING).stream()
                .map(this::toResponse)
                .toList());
        response.setRecentRequests(lendingRequestRepository.findTop10ByOrderByRequestedAtDesc().stream()
                .map(this::toResponse)
                .toList());
        return response;
    }

    private LendingRequest decide(UUID requestId, LoanStatus status, UUID adminId) {
        return mongoTemplate.findAndModify(
                new Query(Criteria.where("_id").is(requestId).and("status").is(LoanStatus.PENDING)),
                new Update().set("status", status).set("decidedAt", Instant.now()).set("adminId", adminId),
                FindAndModifyOptions.options().returnNew(true),
                LendingRequest.class
        );
    }

    private void restoreQuantity(UUID resourceId, int quantity) {
        Resource restored = mongoTemplate.findAndModify(
                new Query(Criteria.where("_id").is(resourceId)),
                new Update().inc("availableQuantity", quantity),
                FindAndModifyOptions.options().returnNew(true),
                Resource.class
        );
        if (restored == null) {
            return;
        }
        if (restored.getAvailableQuantity() > restored.getQuantity()) {
            restored.setAvailableQuantity(restored.getQuantity());
        }
        restored.setStatus(restored.getAvailableQuantity() > 0 ? ResourceStatus.AVAILABLE : ResourceStatus.UNAVAILABLE);
        resourceRepository.save(restored);
    }

    private LendingRequest requirePending(UUID requestId) {
        LendingRequest lendingRequest = lendingRequestRepository.findById(requestId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Lending request not found"));
        if (lendingRequest.getStatus() != LoanStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "This request has already been decided");
        }
        return lendingRequest;
    }

    private LendingResponse toResponse(LendingRequest lendingRequest) {
        LendingResponse response = new LendingResponse();
        response.setId(lendingRequest.getId());
        response.setUserId(lendingRequest.getUserId());
        response.setUserName(userRepository.findById(lendingRequest.getUserId()).map(Users::getFullName).orElse("Unknown user"));
        response.setResourceId(lendingRequest.getResourceId());
        response.setResourceName(resourceRepository.findById(lendingRequest.getResourceId()).map(Resource::getName).orElse("Unknown resource"));
        response.setQuantity(lendingRequest.getQuantity());
        response.setStatus(lendingRequest.getStatus().name());
        response.setRequestedAt(lendingRequest.getRequestedAt());
        response.setDecidedAt(lendingRequest.getDecidedAt());
        response.setAdminId(lendingRequest.getAdminId());
        response.setReturnedAt(lendingRequest.getReturnedAt());
        return response;
    }
}
