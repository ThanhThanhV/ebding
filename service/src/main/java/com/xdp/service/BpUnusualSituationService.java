package com.xdp.service;

import com.xdp.dto.BpUnusualSituationDto;

import com.xdp.model.*;
import com.xdp.repository.*;
import com.xdp.utils.constant.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BpUnusualSituationService  {
    public static final String HANDLE_SITUATION = "HANDLE_SITUATION";
    private final BoRequestReportRepository boRequestReportRepository;
    private final BiddingPackageLetterRepository biddingPackageLetterRepository;
    private final BiddingDecisionNoteRepository biddingDecisionNoteRepository;
    private final HandleSituationLetterRepository handleSituationLetterRepository;
    private final AdjustInvitationDocumentRepository adjustInvitationDocumentRepository;

    //@Transactional(readOnly = true)
    public List<BpUnusualSituationDto> filterByBiddingPackage(Long companyId, String biddingPackageCode){
        List<BpUnusualSituationDto> result = new ArrayList<>();

        List<BidOpenRequestReport> bidOpenRequestReports = boRequestReportRepository.findAllByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);

        for(BidOpenRequestReport item : bidOpenRequestReports){
            BpUnusualSituationDto dto = BpUnusualSituationDto.builder()
                    .id(item.getId())
                    .description(item.getDescription())
                    .state(item.getBorrState())
                    .borrState(item.getBorrState())
                    .type(Constants.BID_OPEN_REQUEST_REPORT)
                    .createDate(item.getCreateDate())
                    .status(item.getStatus())
                    .createBy(item.getCreateBy())
                    .modifiedDate(item.getModifiedDate())
                    .updateBy(item.getUpdateBy())
                    .version(item.getVersion())
                    .processInstanceId(item.getProcessInstanceId())
                    .build();
            result.add(dto);
        }


        List<BiddingPackageLetter> biddingPackageLetters = biddingPackageLetterRepository.findAllByCompanyIdAndBiddingPackageCodeAndStatusAndType
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE, Constants.EXTENSION_LETTER);

        for(BiddingPackageLetter item : biddingPackageLetters){
            BpUnusualSituationDto dto = BpUnusualSituationDto.builder()
                    .id(item.getId())
                    .description(item.getDescription())
                    .state(item.getBplState())
                    .bplState(item.getBplState())
                    .type(Constants.EXTENSION_LETTER)
                    .createDate(item.getCreateDate())
                    .status(item.getStatus())
                    .createBy(item.getCreateBy())
                    .modifiedDate(item.getModifiedDate())
                    .updateBy(item.getUpdateBy())
                    .version(item.getVersion())
                    .build();
            result.add(dto);
        }


        List<BiddingDecisionNote> biddingDecisionNotes = biddingDecisionNoteRepository.findAllByCompanyIdAndBiddingPackageCodeAndStatus
                (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);

        for(BiddingDecisionNote item : biddingDecisionNotes){
            BpUnusualSituationDto dto = BpUnusualSituationDto.builder()
                    .id(item.getId())
                    .code(item.getCode())
//                    .description(item.getDescription())
                    .bdnState(item.getBdnState())
                    .state(item.getBdnState())
                    .type(item.getType())
                    .createDate(item.getCreateDate())
                    .status(item.getStatus())
                    .createBy(item.getCreateBy())
                    .modifiedDate(item.getModifiedDate())
                    .updateBy(item.getUpdateBy())
                    .version(item.getVersion())
                    .build();
            result.add(dto);
        }

        List<HandleSituationLetter> handleSituationLetters =
                handleSituationLetterRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                        (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        for(HandleSituationLetter item : handleSituationLetters){
            BpUnusualSituationDto dto = BpUnusualSituationDto.builder()
                    .id(item.getId())
                    .description(item.getTitle())
                    .state(item.getHslState())
                    .hslState(item.getHslState())
                    .type(HANDLE_SITUATION)
                    .createBy(item.getCreateBy())
                    .createDate(item.getCreateDate())
                    .modifiedDate(item.getModifiedDate())
                    .version(item.getVersion())
                    .build();
            result.add(dto);
        }

        List<AdjustInvitationDocument> adjustInvitationDocuments =
                adjustInvitationDocumentRepository.findByCompanyIdAndBiddingPackageCodeAndStatus
                        (companyId, biddingPackageCode, Constants.ENTITY_ACTIVE);
        for(AdjustInvitationDocument item : adjustInvitationDocuments){
            BpUnusualSituationDto dto = BpUnusualSituationDto.builder()
                    .id(item.getId())
                    .description(item.getTitle())
                    .state(item.getAidState())
                    .aidState(item.getAidState())
                    .type(Constants.ADJUST_INVITATION_DOCUMENT)
                    .createBy(item.getCreateBy())
                    .createDate(item.getCreateDate())
                    .modifiedDate(item.getModifiedDate())
                    .version(item.getVersion())
                    .build();
            result.add(dto);
        }

        List<BpUnusualSituationDto> sortedDto = result.stream()
                .sorted(Comparator.comparing(BpUnusualSituationDto::getCreateDate).reversed())
                .collect(Collectors.toList());
        return sortedDto;
    }
}
