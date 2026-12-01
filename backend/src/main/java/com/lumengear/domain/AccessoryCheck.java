package com.lumengear.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "accessory_checks")
public class AccessoryCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private CheckPhase phase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "checkout_id")
    private CheckoutRecord checkout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id")
    private ReturnRecord returnRecord;

    @Column(name = "accessory_id")
    private Long accessoryId;

    @Enumerated(EnumType.STRING)
    @Column(name = "accessory_type", nullable = false, length = 32)
    private AccessoryType accessoryType;

    @Column(name = "accessory_name", nullable = false, length = 128)
    private String accessoryName;

    @Column(name = "expected_quantity", nullable = false)
    private int expectedQuantity;

    @Column(name = "actual_quantity", nullable = false)
    private int actualQuantity;

    @Column(nullable = false)
    private boolean matched;
}
