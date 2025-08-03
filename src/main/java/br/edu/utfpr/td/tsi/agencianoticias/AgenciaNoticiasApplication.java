package br.edu.utfpr.td.tsi.agencianoticias;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.context.annotation.ImportResource;


import br.edu.utfpr.td.tsi.agencianoticias.model.Report;
import br.edu.utfpr.td.tsi.agencianoticias.service.IndexadorReport;
import br.edu.utfpr.td.tsi.agencianoticias.service.ReportService;


@SpringBootApplication
public class AgenciaNoticiasApplication {
	
	@Autowired
	private ReportService reportService;

	@Autowired
	private IndexadorReport indexadorReport;
	
    public static void main(String[] args) {
        SpringApplication.run(AgenciaNoticiasApplication.class, args);
    }
    
    @PostConstruct
	public void indexarReports() {
		List<Report> reports= reportService.findAll();
		indexadorReport.indexar(reports);
	}
}