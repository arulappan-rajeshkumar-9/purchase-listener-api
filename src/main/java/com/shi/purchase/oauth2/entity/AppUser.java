package com.shi.purchase.oauth2.entity;

import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "app_user")
@Data
public class AppUser {

    @Id
    private String username;
    private String password;
    private String roles;

}