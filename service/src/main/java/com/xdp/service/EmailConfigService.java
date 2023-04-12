package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.bsr.exception.BsrException;
import com.xdp.bsr.handler.HandleJson;
import com.xdp.command.EmailConfigCreateCommand;
import com.xdp.command.StateCreateCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.EmailConfig;
import com.xdp.model.State;
import com.xdp.repository.EmailConfigRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class EmailConfigService extends BaseService<EmailConfig, String, EmailConfigRepository> implements Loggable {

    private HandleJson handleJson;

    private final ObjectMapper mapper;

    public EmailConfigService(EmailConfigRepository repository, ObjectMapper mapper) {
        super(repository);
        this.mapper = mapper;
    }

    public EmailConfig createNextState(EmailConfigCreateCommand command) {
        StringBuilder states = new StringBuilder();
        Optional<EmailConfig> stateOptional = repository.findByRefIdAndRefType(command.getRefId(), command.getRefType());

        if (stateOptional.isPresent()) {
            throw new BsrException(400, "State is existed");
        }

        for (String i : command.getProps()) {
            states.append(i).append(",");
        }

        EmailConfig emailConfig = new EmailConfig();
        emailConfig.setRefId(command.getRefId());
        emailConfig.setRefType(command.getRefType());
        emailConfig.setState(String.valueOf(states));

        String json = null;
        try {
            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            json = ow.writeValueAsString(command.getConfig());
        } catch (JsonProcessingException ex) {

        }
        emailConfig.setProps(json);

        return repository.save(emailConfig);
    }

    public EmailConfig updateNextState(EmailConfigCreateCommand command) {
        StringBuilder states = new StringBuilder();
        Optional<EmailConfig> emailConfigOptional = repository.findByRefIdAndRefType(command.getRefId(), command.getRefType());

        if (emailConfigOptional.isEmpty()) {
            throw new BsrException(400, "State is not existed");
        }
        for (String i : command.getProps()) {
            states.append(i).append(",");
        }

        EmailConfig emailConfig = emailConfigOptional.get();

        emailConfig.setRefId(command.getRefId());
        emailConfig.setRefType(command.getRefType());
        emailConfig.setState(String.valueOf(states));
        String json;
        try {
            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            json = ow.writeValueAsString(command.getConfig());
        } catch (JsonProcessingException ex) {
            throw new BsrException(400, ex.getMessage());
        }
        emailConfig.setProps(json);

        return repository.save(emailConfig);
    }

    public Object getALlProps(String refId, String refType) {
        Optional<EmailConfig> stateOptional = repository.findByRefIdAndRefType(refId, refType);

        if (stateOptional.isEmpty()) {
            throw new BsrException(400, "State is not existed");
        }

        JsonNode rootNode = null;
        try {
            rootNode = mapper.readTree(stateOptional.get().getProps());
        } catch (JsonProcessingException ex) {
            System.out.println(ex.getMessage());
        }
        return rootNode;
    }

//    public List<String> nextState(String currentState, String state){
//        Optional<State> stateOptional = repository.findByCurrentState(currentState);
//
//        if (stateOptional.isEmpty()){
//            throw new BsrException(400, "State is not existed");
//        }
//        if (!checkNextState(currentState, state)){
//            throw new BsrException(400,"State is not valid");
//        }
//        Optional<State> nextStateOptional = repository.findByCurrentState(state);
//        List<String> nextState = List.of(nextStateOptional.get().getNextState().split(","));
//        return nextState;
//    }

}
