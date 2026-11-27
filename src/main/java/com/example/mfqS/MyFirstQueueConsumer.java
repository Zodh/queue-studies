package com.example.mfqS;

import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MyFirstQueueConsumer {

    @RabbitListener(queues = "my_first_queue", ackMode = "MANUAL")
    public void consume(
            @Payload String text,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag,
            @Header(AmqpHeaders.REDELIVERED) boolean redelivered) throws IOException {
        try {
            System.out.printf("%n----- start %d -----%n", deliveryTag);
            System.out.printf("text=%s redelivered=%s%n", text, redelivered);
            process(text, redelivered);
            channel.basicAck(deliveryTag, false);
        } catch (InvalidMessageException ime) {
            channel.basicReject(deliveryTag, false);
        } catch (IllegalStateException ise) {
            channel.basicNack(deliveryTag, false, true);
        } finally {
            System.out.println("----- finish -----");
        }
    }

    private static void process(String text, boolean redelivered) {
        if ("abc".equals(text))
            throw new InvalidMessageException(text);
        if ("work_more".equals(text) && !redelivered) {
            throw new IllegalStateException("processing failed");
        }
        System.out.printf("Received and deleted: %s%n", text);
    }

    static class InvalidMessageException extends RuntimeException {
        public InvalidMessageException(String message) {
            super(message);
            System.out.printf("""
                    Invalid message received and deleted: %s
                    """, message);
        }
    }

}
