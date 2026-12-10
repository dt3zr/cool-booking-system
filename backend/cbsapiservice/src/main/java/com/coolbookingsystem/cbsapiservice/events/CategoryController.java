package com.coolbookingsystem.cbsapiservice.events;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
class CategoryController {

	private final CategoryRepository categories;

	CategoryController(CategoryRepository categories) {
		this.categories = categories;
	}

	/**
	 * Every category in display order. Inactive ones are included because events
	 * keep them and stay filterable (SRS §7.4); forms offer only active ones.
	 */
	@GetMapping
	List<CategoryResponse> list() {
		return categories.findAllByOrderByDisplayOrder()
			.stream()
			.map(category -> new CategoryResponse(category.key(), category.label(), category.active()))
			.toList();
	}

	record CategoryResponse(String key, String label, boolean active) {
	}

}
