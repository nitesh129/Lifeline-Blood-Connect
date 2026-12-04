package com.lifeline.bloodconnect.entity;

import com.lifeline.bloodconnect.entity.enums.BloodGroup;
import com.lifeline.bloodconnect.entity.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "emergency_requests")
@SQLDelete(sql = "UPDATE emergency_requests SET active = false WHERE id = ? AND version = ?")
@SQLRestriction("active = true")
@Getter
@Setter
@NoArgsConstructor
public class EmergencyRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "blood_group", nullable = false, length = 15)
    private BloodGroup bloodGroup;

    @Column(name = "units_needed", nullable = false)
    private int unitsNeeded;

    @Column(name = "units_fulfilled", nullable = false)
    private int unitsFulfilled = 0;

    @Column(nullable = false, length = 20)
    private String urgency = "HIGH";

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private RequestStatus status = RequestStatus.PENDING;

    @Column(name = "escalation_level", nullable = false)
    private int escalationLevel = 0;

    @Version
    private Long version;
}