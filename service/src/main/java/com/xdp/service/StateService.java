package com.xdp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.xdp.ebidding.exception.EBiddingException;
import com.xdp.ebidding.handler.HandleJson;
import com.xdp.command.StateCreateCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.model.State;
import com.xdp.repository.StateRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class StateService extends BaseService<State, String, StateRepository> implements Loggable {

    private HandleJson handleJson;

    private final ObjectMapper mapper;

    public StateService(StateRepository repository, ObjectMapper mapper) {
        super(repository);
        this.mapper = mapper;
    }

    public State createNextState(StateCreateCommand command) {
        StringBuilder states = new StringBuilder();
        Optional<State> stateOptional = repository.findByRefIdAndRefType(command.getRefId(), command.getRefType());

        if (stateOptional.isPresent()) {
            throw new EBiddingException(400, "State is existed");
        }

        for (String i : command.getState()) {
            states.append(i).append(",");
        }

        State state = new State();
        state.setRefId(command.getRefId());
        state.setRefType(command.getRefType());
        state.setState(String.valueOf(states));

        String json = null;
        try {
            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            json = ow.writeValueAsString(command.getConfig());
        } catch (JsonProcessingException ex) {

        }
        state.setConfig(json);

        return repository.save(state);
    }

    public State updateNextState(StateCreateCommand command) {
        StringBuilder states = new StringBuilder();
        Optional<State> stateOptional = repository.findByRefIdAndRefType(command.getRefId(), command.getRefType());

        if (stateOptional.isEmpty()) {
            throw new EBiddingException(400, "State is not existed");
        }
        for (String i : command.getState()) {
            states.append(i).append(",");
        }

        State state = stateOptional.get();

        state.setRefId(command.getRefId());
        state.setRefType(command.getRefType());
        state.setState(String.valueOf(states));
        String json;
        try {
            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            json = ow.writeValueAsString(command.getConfig());
        } catch (JsonProcessingException ex) {
            throw new EBiddingException(400, ex.getMessage());
        }
        state.setConfig(json);

        return repository.save(state);
    }

    public List<JsonNode> getNextState(String refId, String refType, String state) {
        Optional<State> stateOptional = repository.findByRefIdAndRefType(refId, refType);

        if (stateOptional.isEmpty()) {
            throw new EBiddingException(400, "State is not existed");
        }

        JsonNode rootNode = null;
        try {
            rootNode = mapper.readTree(stateOptional.get().getConfig());
        } catch (JsonProcessingException ex) {
            System.out.println(ex.getMessage());
        }

        if (rootNode.get(state) == null) {
            throw new EBiddingException(400, "State is not valid");
        } else {
            return Arrays.asList(rootNode.get(state));
        }

    }

    public JsonNode getNextOrder(String refId, String refType, String state) {
        Optional<State> stateOptional = repository.findByRefIdAndRefType(refId, refType);

        if (stateOptional.isEmpty()) {
            throw new EBiddingException(400, "State is not existed");
        }

        JsonNode rootNode = null;
        try {
            rootNode = mapper.readTree(stateOptional.get().getConfig());
        } catch (JsonProcessingException ex) {
            System.out.println(ex.getMessage());
        }

        if (rootNode.get(state) == null) {
            throw new EBiddingException(400, "State is not valid");
        } else {
            return rootNode.get(state);
        }

    }

    public boolean validateNextState(String refId, String refType, String currentState, String nextState) {
        Optional<State> stateOptional = repository.findByRefIdAndRefType(refId, refType);

        if (stateOptional.isEmpty()) {
            throw new EBiddingException(400, "State is not existed");
        }

        JsonNode rootNode = null;
        try {
            rootNode = mapper.readTree(stateOptional.get().getConfig());
        } catch (JsonProcessingException ex) {
            System.out.println(ex.getMessage());
        }

        if(rootNode.get(currentState) == null){
            return false;
        }
        for(JsonNode item : rootNode.get(currentState)){
            if(item.asText().equals(nextState)){
                return true;
            }
        }
        return false;
    }

    public boolean checkNextState(String refId, String refType, String state) {
        Optional<State> stateOptional = repository.findByRefIdAndRefType(refId, refType);

        if (stateOptional.isEmpty()) {
            throw new EBiddingException(400, "State is not existed");
        }

        JsonNode rootNode = null;
        try {
            rootNode = mapper.readTree(stateOptional.get().getConfig());
        } catch (JsonProcessingException ex) {
            System.out.println(ex.getMessage());
        }
        if (rootNode.get(state) == null) {
            return false;
        } else {
            return true;
        }
    }

//    public boolean checkNextStateAvailable(String refId, String refType, String state) {
//        State stateObj = repository.findByRefIdAndRefType(refId, refType).orElseThrow(
//                () -> new EBiddingException(400, "State is not existed"));
//
//        JsonNode rootNode = null;
//        try {
//            rootNode = mapper.readTree(stateObj.getConfig());
//        } catch (JsonProcessingException ex) {
//            System.out.println(ex.getMessage());
//        }
//        if (rootNode.get(state) == null) {
//            return false;
//        } else {
//            return true;
//        }
//    }


    public List getAllStates(String refId, String refType) {
        Optional<State> stateOptional = repository.findByRefIdAndRefType(refId, refType);

        if (stateOptional.isEmpty()) {
            throw new EBiddingException(400, "State is not existed");
        }
        String states = stateOptional.get().getState();
        if (states == null || states.equals("")) {
            return new ArrayList<>();
        } else
            return List.of(states.split(","));
    }

//    public List<String> nextState(String currentState, String state){
//        Optional<State> stateOptional = repository.findByCurrentState(currentState);
//
//        if (stateOptional.isEmpty()){
//            throw new EBiddingException(400, "State is not existed");
//        }
//        if (!checkNextState(currentState, state)){
//            throw new EBiddingException(400,"State is not valid");
//        }
//        Optional<State> nextStateOptional = repository.findByCurrentState(state);
//        List<String> nextState = List.of(nextStateOptional.get().getNextState().split(","));
//        return nextState;
//    }

}
