package at.fhtw.tour_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TourAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(TourAppApplication.class, args);
	}

}
