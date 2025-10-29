package ru.bell.services.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.model.Car;
import ru.bell.repositories.CarRepositoryJpa;

@Service
public class CarKafkaListener {

    private static final Logger logger = LoggerFactory.getLogger(CarKafkaListener.class);
    private final CarRepositoryJpa carRepository;

    public CarKafkaListener(CarRepositoryJpa carRepository) {
        this.carRepository = carRepository;
    }

    @KafkaListener(topics = "${kafka.topic.cars}",  groupId = "cars-group")
    @Transactional
    public void processCarMessage(Car car) {
        try {
            logger.info("Обработка автомобиля из Kafka: {}", car.getVINNumber());

            if (carRepository.existsById(car.getVINNumber())) {
                logger.error("Автомобиль с VIN {} уже существует", car.getVINNumber());
                return;
            }

            Car savedCar = carRepository.save(car);
            logger.info("Автомобиль сохранен в базу данных: {}", savedCar.getVINNumber());

        } catch (Exception e) {
            logger.error("Ошибка при обработке автомобиля: {}", car.getVINNumber(), e);
        }
    }
}
