package com.NewProject.websie.model;

import jakarta.persistence.*;


@Entity
@Table(name = "users")
public class login {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;


private String gmail;
private String password;

    public login() {

    }

    public login(String gmail, String password) {
        this.id=id;
        this.gmail = gmail;
        this.password = password;
    }
 public int getId(){
        return id;
 }
    public String getGmail() {
        return gmail;
    }
 public void setId(int id){
        this.id = id;
 }
    public void setGmail(String gmail) {
        this.gmail = gmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "login{" +
                "id='" + id + '\''+
                "gmail='" + gmail + '\'' +
                ", password='" + password + '\'' +
                '}';
    }


}
