package com.xdp.service;

import com.xdp.bsr.exception.BsrException;
import com.xdp.bsr.handler.HandleJson;
import com.xdp.command.StateCreateCommand;
import com.xdp.lib.service.BaseService;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.StringUtil;
import com.xdp.model.State;
import com.xdp.repository.StateRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class StateService extends BaseService<State, String, StateRepository> implements Loggable {

    private HandleJson handleJson;
    public StateService(StateRepository repository) {
        super(repository);
    }

    public State createNextState(StateCreateCommand command){
        StringBuilder states = new StringBuilder();
        Optional<State> stateOptional = repository.findByCurrentState(command.getCurrentState());

        if (stateOptional.isPresent()){
            throw new BsrException(400, "State is existed");
        }

        for (String a : command.getNextState()) {
            states.append(a).append(",");
        }

        State state = new State();
        state.setCurrentState(command.getCurrentState());
        state.setNextState(String.valueOf(states));
        return repository.save(state);
    }

    public State updateNextState(StateCreateCommand command){
        StringBuilder states = new StringBuilder();
        Optional<State> stateOptional = repository.findByCurrentState(command.getCurrentState());

        if (stateOptional.isEmpty()){
            throw new BsrException(400, "State is not existed");
        }

        for (String a : command.getNextState()) {
            states.append(a).append(",");
        }

        State state = stateOptional.get();
        state.setCurrentState(command.getCurrentState());
        state.setNextState(String.valueOf(states));
        return repository.save(state);
    }

    public List<String> getNextState(String currentState){
        Optional<State> stateOptional = repository.findByCurrentState(currentState);

        if (stateOptional.isEmpty()){
            throw new BsrException(400, "State is not existed");
        }

        List<String> nextState = List.of(stateOptional.get().getNextState().split(","));
        return nextState;
    }

    public boolean checkNextState(String currentState, String state){
        Optional<State> stateOptional = repository.findByCurrentState(currentState);

        if (stateOptional.isEmpty()){
            throw new BsrException(400, "State is not existed");
        }

        if (stateOptional.get().getNextState().contains(state)){
            return true;
        }
        else return false;
    }

    public List<String> nextState(String currentState, String state){
        Optional<State> stateOptional = repository.findByCurrentState(currentState);

        if (stateOptional.isEmpty()){
            throw new BsrException(400, "State is not existed");
        }
        if (!checkNextState(currentState, state)){
            throw new BsrException(400,"State is not valid");
        }
        Optional<State> nextStateOptional = repository.findByCurrentState(state);
        List<String> nextState = List.of(nextStateOptional.get().getNextState().split(","));
        return nextState;
    }

}
