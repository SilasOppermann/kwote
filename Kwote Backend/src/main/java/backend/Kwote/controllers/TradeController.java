package backend.Kwote.controllers;

import backend.Kwote.dtos.CompanyDto;
import backend.Kwote.dtos.TradeDto;
import backend.Kwote.dtos.TradeListDto;
import backend.Kwote.dtos.TradePostDto;
import backend.Kwote.services.TradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/trade/")
@EnableMethodSecurity
public class TradeController {
    @Autowired
    TradeService tradeService;
    @PostMapping
    ResponseEntity<?> postTrade (@RequestBody TradePostDto tradePostDto){

        return ResponseEntity.ok(tradeService.postTrade(tradePostDto));
    }
    @GetMapping("admin")
    ResponseEntity<List<TradeDto>> getTrades (){
        return ResponseEntity.ok(tradeService.getTrades());
    }

    @GetMapping
    ResponseEntity<TradeListDto> getValidTrades() {
        return ResponseEntity.ok(tradeService.getValidTrades());
    }

    @PutMapping
    ResponseEntity<TradeDto> putTrade(@RequestBody TradeDto tradeDto) {
        return ResponseEntity.ok(tradeService.updateTrade(tradeDto));
    }

    @DeleteMapping("{tradeId}")
    ResponseEntity<?> deleteTrade(@PathVariable Integer tradeId) {
         return tradeService.deleteTrade(tradeId);
    }
}
