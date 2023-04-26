package com.xdp.extern;

import com.xdp.dto.UserInfoDto;
import com.xdp.lib.dto.BaseResponse;
import com.xdp.lib.utils.Loggable;
import com.xdp.lib.utils.MapperUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.xdp.user.share.UserService;

import java.net.URI;
import java.util.Map;

@Service
@Log4j2
@RequiredArgsConstructor
public class UserExternService implements Loggable {
    @Autowired
    UserService userService;

    public UserInfoDto getUserInfoByUserName(String userId, long companyId, String userName) {
        Map<String, Object> mapUser = userService.getUserByUserName(companyId, userName);
        return MapperUtils.map(mapUser, UserInfoDto.class);
    }
}
