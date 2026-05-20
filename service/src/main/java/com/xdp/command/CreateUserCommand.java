package com.xdp.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
public class CreateUserCommand implements Serializable {
//    @NotNull
    private Long companyId;
    @NotNull
    private String password;
    @NotNull
    private String email;
    @NotNull
    private Integer status;

    private String firstName;
    private String lastName;
    private String middleName;
    private Instant birthDate;
    private String phone;

}
