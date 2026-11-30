
package com.revature.project1.repository.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "account_owners",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_account_owner",
                columnNames = {"account_id", "user_id"}
        )
)
public class AccountOwner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "owner_record_id")
    private Long ownerRecordId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Constructors

    public AccountOwner() {
    }

    public AccountOwner(Account account, User user) {
        this.account = account;
        this.user = user;
    }

    // Getters and Setters

    public Long getOwnerRecordId() {
        return ownerRecordId;
    }

    public void setOwnerRecordId(Long ownerRecordId) {
        this.ownerRecordId = ownerRecordId;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
