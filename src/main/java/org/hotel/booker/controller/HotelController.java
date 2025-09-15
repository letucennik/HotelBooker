package org.hotel.booker.controller;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.controller.dto.ErrorResponse;
import org.hotel.booker.model.Hotel;
import org.hotel.booker.service.HotelService;
import org.hotel.booker.service.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    public ResponseEntity<Hotel> createHotel(@RequestBody Hotel hotel) {
        Hotel createdHotel = hotelService.createHotel(hotel);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdHotel.getId())
                .toUri();
        return ResponseEntity.created(location).body(createdHotel);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Hotel> getHotelById(@PathVariable String id) {
        Hotel hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(hotel);
    }

    /**
     * Получает список всех отелей с пагинацией или выполняет поиск.
     * Если параметр 'search' предоставлен, выполняется полнотекстовый поиск.
     * Иначе возвращается постраничный список всех отелей.
     *
     * @param search   Строка для полнотекстового поиска (опционально).
     * @param pageable Параметры пагинации (page, size, sort).
     * @return Ответ 200 OK со страницей отелей.
     */
    @GetMapping
    public ResponseEntity<Page<Hotel>> findHotels(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        Page<Hotel> hotelPage;
        if (search != null && !search.isBlank()) {
            hotelPage = hotelService.searchHotels(search, pageable);
        } else {
            hotelPage = hotelService.getAllHotels(pageable);
        }

        return ResponseEntity.ok(hotelPage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Hotel> updateHotel(@PathVariable String id, @RequestBody Hotel hotelDetails) {
        Hotel updatedHotel = hotelService.updateHotel(id, hotelDetails);
        return ResponseEntity.ok(updatedHotel);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHotel(@PathVariable String id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NotFoundException.class)
    public ErrorResponse handleNotFoundException(NotFoundException ex) {
        return new ErrorResponse(ex.getMessage());
    }
}
