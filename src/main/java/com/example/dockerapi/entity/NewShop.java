package com.example.dockerapi.entity;

/** shops に新しく登録するデータ。登録すると、DB が付けた id が入る */
public class NewShop {

    private Long id;
    private final String name;
    private final String phone;
    private final String address;
    private final String accountStatus;

    public NewShop(String name, String phone, String address, String accountStatus) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.accountStatus = accountStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
}
