package com.riseupcoder.userservice.seller;

import com.riseupcoder.userservice.common.exception.APIException;
import com.riseupcoder.userservice.keycloak.KeycloakRoleServiceImpl;
import com.riseupcoder.userservice.seller.dto.request.SellerOnboardingRequest;
import com.riseupcoder.userservice.seller.dto.request.UpdateSellerProfileRequest;
import com.riseupcoder.userservice.seller.dto.request.UpdateStoreStatusRequest;
import com.riseupcoder.userservice.seller.dto.response.SellerProfileResponse;
import com.riseupcoder.userservice.seller.mapper.SellerProfileMapper;
import com.riseupcoder.userservice.user.UserProfile;
import com.riseupcoder.userservice.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellerRepository;
    private final SellerProfileMapper sellerProfileMapper;
    private final UserRepository userRepository;
    private final KeycloakRoleServiceImpl keycloakRoleService;

    public SellerServiceImpl(SellerRepository sellerRepository, SellerProfileMapper sellerProfileMapper, UserRepository userRepository, KeycloakRoleServiceImpl keycloakRoleService) {
        this.sellerRepository = sellerRepository;
        this.sellerProfileMapper = sellerProfileMapper;
        this.userRepository = userRepository;
        this.keycloakRoleService = keycloakRoleService;
    }

    @Transactional
    @Override
    public SellerProfileResponse onboardSeller(String userId, SellerOnboardingRequest request) {

        UserProfile userProfile = userRepository.findById(userId)
                .orElseThrow(() -> new APIException("UserProfile",
                        "UserProfile not found", HttpStatus.NOT_FOUND
                ));

        // check if seller profile already exists
        boolean sellerExists = sellerRepository.existsByUserId(userId);

        if (sellerExists) {
            throw new APIException("SellerProfile", "SellerProfile already exists",
                    HttpStatus.CONFLICT
            );
        }

        SellerProfile sellerProfile = new SellerProfile();

        sellerProfile.setStoreName(request.storeName());
        sellerProfile.setDescription(request.description());
        sellerProfile.setStatus(StoreStatus.ACTIVE);
        sellerProfile.setUserProfile(userProfile);

        sellerRepository.save(sellerProfile);

        // assign seller role to this new seller profile
        keycloakRoleService.assignSellerRole(userId);

        return sellerProfileMapper.toSellerProfileResponse(sellerProfile);
    }

    @Override
    public SellerProfileResponse getSellerProfile(String userId) {

        SellerProfile sellerProfile = sellerRepository.findByUserId(userId)
                .orElseThrow(() -> new APIException("SellerProfile",
                        "Seller Profile doesn't exists.", HttpStatus.NOT_FOUND
                ));

        return sellerProfileMapper.toSellerProfileResponse(sellerProfile);
    }

    @Transactional
    @Override
    public SellerProfileResponse updateSellerProfile(String userId, UpdateSellerProfileRequest request) {

        SellerProfile sellerProfile = sellerRepository.findByUserId(userId)
                .orElseThrow(() -> new APIException("SellerProfile",
                        "Seller Profile doesn't exists.", HttpStatus.NOT_FOUND
                ));

        sellerProfileMapper.updateSellerProfile(request, sellerProfile);

        return sellerProfileMapper.toSellerProfileResponse(sellerProfile);
    }

    @Transactional
    @Override
    public SellerProfileResponse updateStoreStatus(String userId, UpdateStoreStatusRequest request) {

        if (request.status() == StoreStatus.SUSPENDED)
            throw new APIException("Invalid Store Status",
                    "Sellers cannot suspend their own stores.", HttpStatus.BAD_REQUEST);

        SellerProfile sellerProfile = sellerRepository.findByUserId(userId)
                .orElseThrow(() -> new APIException("SellerProfile",
                        "Seller Profile doesn't exists.", HttpStatus.NOT_FOUND
                ));

        sellerProfile.setStatus(request.status());

        return sellerProfileMapper.toSellerProfileResponse(sellerProfile);
    }
}
