package com.xdp.service;

import com.xdp.command.HsCreateUpdateCommand;
import com.xdp.dto.HandleSituationDetailDto;
import com.xdp.dto.HandleSituationLetterDto;
import com.xdp.lib.exceptions.BusinessException;
import com.xdp.lib.utils.Constants;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import com.xdp.model.HandleSituationLetter;
import com.xdp.repository.HandleSituationLetterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Log4j2
@RequiredArgsConstructor
public class HandleSituationLetterService implements Loggable {
    private final HandleSituationLetterRepository handleSituationLetterRepository;
    private final HandleSituationDetailService handleSituationDetailService;

    @Transactional
    public HandleSituationLetter create(Long companyId, String actorId, HsCreateUpdateCommand command){
        HandleSituationLetter handleSituationLetter = HandleSituationLetter.builder()
                .companyId(companyId)
                .biddingPackageCode(command.getBiddingPackageCode())
                .legalBase(command.getLegalBase())
                .additionalGrounds(command.getAdditionalGrounds())
                .documentReleaseMethod(command.getDocumentReleaseMethod())
                .state("NEW")
                .createBy(actorId)
                .build();
        HandleSituationLetter hsLetter = handleSituationLetterRepository.save(handleSituationLetter);

//        create or update detail of handle situation letter
        handleSituationDetailService.createOrUpdate(companyId, actorId, hsLetter.getId(), command.getHsDetails());
        return hsLetter;
    }

    @Transactional
    public HandleSituationLetter update(Long companyId, String actorId, String id, HsCreateUpdateCommand command){
        return null;
    }

    @Transactional(readOnly = true)
    public HandleSituationLetterDto findOne(Long companyId, String actorId, String id){
        Optional<HandleSituationLetter> handleSituationLetterOptional = handleSituationLetterRepository
                .findByCompanyIdAndIdAndStatus(companyId, id, Constants.ENTITY_ACTIVE);
        if(handleSituationLetterOptional.isEmpty()){
            throw new BusinessException("handle_situation_letter_not_found");
        }
        HandleSituationLetter handleSituationLetter = handleSituationLetterOptional.get();
        HandleSituationLetterDto dto = MapperUtils.map(handleSituationLetter, HandleSituationLetterDto.class);
        List<HandleSituationDetailDto> detailDtos = handleSituationDetailService.findByHsLetter(companyId, handleSituationLetter.getId());
        if(detailDtos.size() > 0){
            dto.setHsDetails(detailDtos);
        }
        return dto;
    }
}
