package ru.bell.services.rabbitmq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Car;
import ru.bell.repositories.CarRepositoryJpa;

@Service
public class CarMessageListener {

    private static final Logger logger = LoggerFactory.getLogger(CarMessageListener.class);
    private final CarRepositoryJpa carRepository;

    public CarMessageListener(CarRepositoryJpa carRepository) {
        this.carRepository = carRepository;
    }

    @RabbitListener(queues = "${rabbitmq.car.queue}")
    @Transactional
    public void processCarMessage(Car car) {
        try {
            logger.info("Обработка машины : {}", car.getVINNumber());

            if (carRepository.existsById(car.getVINNumber())) {
                logger.error("Машина с номером {} уже существует", car.getVINNumber());
                return;
            }

            Car savedCar = carRepository.save(car);
            logger.info("Машина сохранена в базу данных: {}", savedCar.getVINNumber());

        } catch (Exception e) {
            logger.error("Ошибка обработки машины: {}", car.getVINNumber(), e);
        }
    }
}