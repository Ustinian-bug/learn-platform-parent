package com.mzstarter.authserver.service;

import com.mzstarter.authserver.entity.dto.WxLoginDTO;
import com.mzstarter.authserver.entity.vo.LoginVO;

public interface WxLoginService {
    LoginVO wxLogin(WxLoginDTO dto);
}