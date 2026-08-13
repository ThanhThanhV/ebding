package com.xdp.service;

import com.xdp.dto.CompetitiveEvaluationDto;
import com.xdp.model.CompetitiveEvaluationSelection;
import com.xdp.repository.CompetitiveEvaluationSelectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompetitiveEvaluationSelectionService {
    private final CompetitiveEvaluationSelectionRepository selectionRepository;

    public List<CompetitiveEvaluationDto.SelectionItem> byPackageAndVendor(Long companyId, CompetitiveEvaluationDto.SelectionItem dto) {
        List<CompetitiveEvaluationSelection> selections =
                selectionRepository.findAllByCompanyIdAndBiddingPackageCodeAndSelectedVendorCode(companyId, dto.getBiddingPackageCode(), dto.getSelectedVendorCode());
        if (selections == null || selections.isEmpty()) {
            return List.of();
        }
        return selections.stream().map(s -> {
            CompetitiveEvaluationDto.SelectionItem item = new CompetitiveEvaluationDto.SelectionItem();
            item.setStep(s.getStep());
            item.setItemCode(s.getItemCode());
            item.setItemName(s.getItemName());
            item.setQuantity(s.getQuantity());
            item.setSelectedVendorCode(s.getSelectedVendorCode());
            item.setDescription(s.getDescription());
            item.setUnitPrice(s.getUnitPrice());
            item.setTotalPrice(s.getTotalPrice());
            item.setBiddingPackageCode(s.getBiddingPackageCode());
            item.setItemNameReplace(s.getItemNameReplace());
            item.setItemCodeReplace(s.getItemCodeReplace());
            return item;
        }).toList();
    }
}
