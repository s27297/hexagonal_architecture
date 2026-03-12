package com.pjatk.project1.adapters.web.contract.users;

import com.pjatk.project1.domain.User;

public record UserLoginDto(String login){
    public static UserLoginDto from(User user){return new UserLoginDto(user.getLogin());}
}
