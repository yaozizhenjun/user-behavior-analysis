package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.FilterOperator;
import com.yaozizhenjun.uba.domain.permission.model.FilterValueType;
import com.yaozizhenjun.uba.domain.permission.model.RowFilterExpression;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

@Embeddable
public class RowPermissionFilterJpaEmbeddable {

    @Column(name = "field_name", nullable = false, length = 128)
    private String fieldName;

    @Column(name = "field_label", length = 128)
    private String fieldLabel;

    @Enumerated(EnumType.STRING)
    @Column(name = "operator", nullable = false, length = 32)
    private FilterOperator operator;

    @Enumerated(EnumType.STRING)
    @Column(name = "right_type", nullable = false, length = 32)
    private FilterValueType rightType;

    @Column(name = "right_value", nullable = false, length = 256)
    private String rightValue;

    @Column(name = "right_label", length = 128)
    private String rightLabel;

    protected RowPermissionFilterJpaEmbeddable() {
    }

    RowPermissionFilterJpaEmbeddable(RowFilterExpression expression) {
        this.fieldName = expression.getFieldName();
        this.fieldLabel = expression.getFieldLabel();
        this.operator = expression.getOperator();
        this.rightType = expression.getRightType();
        this.rightValue = expression.getRightValue();
        this.rightLabel = expression.getRightLabel();
    }

    RowFilterExpression toDomain() {
        return new RowFilterExpression(fieldName, fieldLabel, operator, rightType, rightValue, rightLabel);
    }
}
