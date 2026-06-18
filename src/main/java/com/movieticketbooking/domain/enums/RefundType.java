package com.movieticketbooking.domain.enums;

public enum RefundType {
    EXPIRY_BY_TIME {
        @Override
        public <T, P> T accept(P data, RefundTypeVisitor<T, P> visitor) {
            return visitor.visitExpiryByTime(data);
        }
    };

    public abstract <T, P> T accept(P data, RefundTypeVisitor<T, P> visitor);

    public interface RefundTypeVisitor<T, P> {
        T visitExpiryByTime(P data);
    }
}
