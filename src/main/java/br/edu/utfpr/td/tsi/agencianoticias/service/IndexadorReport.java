package br.edu.utfpr.td.tsi.agencianoticias.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.Http2SolrClient;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.SolrInputDocument;
import org.springframework.stereotype.Component;

import br.edu.utfpr.td.tsi.agencianoticias.model.Report;

@Component
public class IndexadorReport {

	public void indexar(List<Report> reports) {
		String urlString = "http://localhost:8983/solr/Reports";
		Http2SolrClient solr = new Http2SolrClient.Builder(urlString).build();
		List<SolrInputDocument> documents = new ArrayList<SolrInputDocument>();
		for (Report report : reports) {
			SolrInputDocument document = new SolrInputDocument();
			document.addField("id", report.getId());
			document.addField("conteudo", report.getContent());
			documents.add(document);
		}

		try {
			solr.add(documents);
			solr.commit();
			solr.close();
		} catch (SolrServerException | IOException e) {
			e.printStackTrace();
		}
	}

	public List<String> procurar(String campo, String termo) {
		System.out.println("Entrei aqui...");
		List<String> ids = new ArrayList<String>();

		String urlString = "http://localhost:8983/solr/Reports";
		Http2SolrClient solr = new Http2SolrClient.Builder(urlString).build();

		SolrQuery query = new SolrQuery();
		query.set("q", String.format("%s:%s", campo, termo));
		QueryResponse response;
		try {
			response = solr.query(query);
			SolrDocumentList docList = response.getResults();

			for (SolrDocument doc : docList) {
				String idReport = doc.getFieldValue("id").toString();
				ids.add(idReport);
			}
		} catch (SolrServerException | IOException e) {
			e.printStackTrace();
		}

		solr.close();
		return ids;
	}

}
