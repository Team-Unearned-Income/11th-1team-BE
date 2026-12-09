package org.example.knockin.payment.seed;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.global.seed.SeedDataEvents;
import org.example.knockin.payment.entity.Payment;
import org.example.knockin.payment.entity.PaymentStatus;
import org.example.knockin.payment.entity.PaymentType;
import org.example.knockin.payment.entity.Point;
import org.example.knockin.payment.entity.PointLog;
import org.example.knockin.payment.entity.VarianceType;
import org.example.knockin.payment.repository.PaymentRepository;
import org.example.knockin.payment.repository.PointLogRepository;
import org.example.knockin.payment.repository.PointRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("!prod")
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class PaymentSeedDataListener {

    private final PaymentRepository paymentRepository;
    private final PointRepository pointRepository;
    private final PointLogRepository pointLogRepository;

    @EventListener
    public void handle(SeedDataEvents.CreatePayments event) {
        var memberId = event.getMemberId();

        Payment payment = Payment.builder()
                .memberId(memberId)
                .paymentKey("payment_key_sample_123")
                .amount(10000L)
                .type(PaymentType.CARD)
                .status(PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        Point point = Point.builder()
                .memberId(memberId)
                .points(1000L)
                .build();
        pointRepository.save(point);

        PointLog pointLog = PointLog.builder()
                .memberId(memberId)
                .points(1000L)
                .reason("신규 가입 리워드 포인트 지급")
                .variance(VarianceType.INCREASE)
                .build();
        pointLogRepository.save(pointLog);

        event.complete(true);
    }

    @EventListener
    public void handle(SeedDataEvents.CreateLoadPayments event) {
        var memberIds = event.getMemberIds();

        int recordCount = memberIds.size();

        List<Payment> payments = new ArrayList<>(recordCount);
        List<Point> points = new ArrayList<>(recordCount);
        List<PointLog> pointLogs = new ArrayList<>(recordCount);

        for (int i = 0; i < recordCount; i++) {
            payments.add(Payment.builder()
                    .memberId(memberIds.get(i))
                    .paymentKey("load_test_payment_" + (i + 1))
                    .amount(10000L + i)
                    .type(PaymentType.CARD)
                    .status(PaymentStatus.PENDING)
                    .build());
            points.add(Point.builder().memberId(memberIds.get(i)).points(1000L + i).build());
            pointLogs.add(PointLog.builder()
                    .memberId(memberIds.get(i))
                    .points(1000L + i)
                    .reason("부하 테스트 포인트 " + (i + 1))
                    .variance(VarianceType.INCREASE)
                    .build());
        }

        paymentRepository.saveAll(payments);
        pointRepository.saveAll(points);
        pointLogRepository.saveAll(pointLogs);

        event.complete(true);
    }
}
