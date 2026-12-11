package com.riseupcoder.userservice.user;

import com.riseupcoder.userservice.common.AbstractAuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserProfile extends AbstractAuditingEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String displayName;
}
