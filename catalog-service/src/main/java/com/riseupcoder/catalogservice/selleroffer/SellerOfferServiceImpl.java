package com.riseupcoder.catalogservice.selleroffer;

import com.riseupcoder.catalogservice.book.Book;
import com.riseupcoder.catalogservice.book.BookRepository;
import com.riseupcoder.catalogservice.exception.ResourceNotFoundException;
import com.riseupcoder.catalogservice.selleroffer.dto.request.CreateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.request.UpdateSellerOfferRequest;
import com.riseupcoder.catalogservice.selleroffer.dto.response.SellerOfferPageResponse;
import com.riseupcoder.catalogservice.selleroffer.dto.response.SellerOfferResponse;
import com.riseupcoder.catalogservice.selleroffer.mapper.SellerOfferMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SellerOfferServiceImpl implements SellerOfferService {

    private final BookRepository bookRepository;
    private final SellerOfferRepository sellerOfferRepository;
    private final SellerOfferMapper sellerOfferMapper;

    public SellerOfferServiceImpl(BookRepository bookRepository, SellerOfferRepository sellerOfferRepository, SellerOfferMapper sellerOfferMapper) {
        this.bookRepository = bookRepository;
        this.sellerOfferRepository = sellerOfferRepository;
        this.sellerOfferMapper = sellerOfferMapper;
    }

    @Transactional
    @Override
    public SellerOfferResponse createOffer(String sellerUserId, Long bookId, CreateSellerOfferRequest createSellerOfferRequest) {

        Book book = bookRepository.findById(bookId).orElseThrow(
                () -> new ResourceNotFoundException("Book", "bookId", bookId.toString()));

        SellerOffer sellerOffer = sellerOfferMapper.toSellerOffer(createSellerOfferRequest);
        sellerOffer.setBook(book);
        sellerOffer.setSellerUserId(sellerUserId);

        SellerOffer savedSellerOffer = sellerOfferRepository.save(sellerOffer);

        return sellerOfferMapper.toSellerOfferResponse(savedSellerOffer);
    }

    @Transactional(readOnly = true)
    @Override
    public List<SellerOfferResponse> getOffersByBookId(Long bookId) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book",
                        "bookId", bookId.toString()
                ));

        List<SellerOffer> sellerOffers = sellerOfferRepository
                .findAllByBook_IdAndAvailableTrue(bookId);

        if (sellerOffers.isEmpty())
            return List.of();

        return sellerOffers.stream()
                .map(sellerOfferMapper::toSellerOfferResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public SellerOfferResponse getOfferById(Long offerId) {

        SellerOffer sellerOffer = sellerOfferRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("SellerOffer",
                        "offerId", offerId.toString()
                ));

        return sellerOfferMapper.toSellerOfferResponse(sellerOffer);
    }

    @Transactional(readOnly = true)
    @Override
    public SellerOfferPageResponse getMyOffers(int page, String sellerUserId) {

        Pageable pageable = PageRequest.of(page, 20);

        Page<SellerOffer> sellerOfferPage = sellerOfferRepository
                .findAllBySellerUserId(sellerUserId, pageable);

        List<SellerOfferResponse> sellerOfferResponses = sellerOfferPage
                .getContent()
                .stream()
                .map(sellerOfferMapper::toSellerOfferResponse)
                .toList();

        return SellerOfferPageResponse.builder()
                .sellerOffers(sellerOfferResponses)
                .page(sellerOfferPage.getNumber())
                .pageSize(sellerOfferPage.getSize())
                .totalElements(sellerOfferPage.getTotalElements())
                .totalPages(sellerOfferPage.getTotalPages())
                .isLastPage(sellerOfferPage.isLast())
                .build();

    }

    @Transactional
    @Override
    public SellerOfferResponse updateOffer(String sellerUserId, UpdateSellerOfferRequest request, Long offerId) {

        SellerOffer existingSellerOffer = sellerOfferRepository.findBySellerUserIdAndId(sellerUserId, offerId)
                .orElseThrow(() -> new ResourceNotFoundException("SellerOffer", "offerId", offerId.toString()));

        sellerOfferMapper.updateEntity(request, existingSellerOffer);

        return sellerOfferMapper.toSellerOfferResponse(existingSellerOffer);
    }

    @Transactional
    @Override
    public void deleteOffer(String sellerUserId, Long offerId) {

        int deletedRows = sellerOfferRepository.deleteBySellerUserIdAndId(sellerUserId, offerId);

        if (deletedRows == 0)
            throw new ResourceNotFoundException("SellerOffer", "offerId", offerId.toString());
    }
}
