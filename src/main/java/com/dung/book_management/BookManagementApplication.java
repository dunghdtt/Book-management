package com.dung.book_management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

//(@Configuration + EnableConfiguration + @ComponentScan)
@OpenAPIDefinition(info = @Info(title = "Library API", version = "v1", description = "API quan ly sach, tac gia, the loai"))
@SpringBootApplication
public class BookManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookManagementApplication.class, args);
	}

}
