package application;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Comparator;
import model.Sale;

public class ProgramAnalysis1 {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		System.out.print("Entre o caminho do arquivo: ");
		String path = sc.nextLine();

		List<Sale> list = new ArrayList<>();

		try (BufferedReader br = new BufferedReader(new FileReader(path))) {
			String line = br.readLine();
			boolean hasHeader = false;

			if (line != null) {
				String trimmed = line.trim();
				if (trimmed.toLowerCase().contains("month") || !trimmed.matches("^\\d+.*")) {
					hasHeader = true;
				}
			}

			if (!hasHeader && line != null) {
				parseLine(line, list);
			}

			while ((line = br.readLine()) != null) {
				parseLine(line, list);
			}

			System.out.println();
			System.out.println("Cinco primeiras vendas de 2016 de maior preço médio");
			list.stream().filter(s -> s.getYear() != null && s.getYear() == 2016)
					.sorted(Comparator.comparingDouble(Sale::averagePrice).reversed()).limit(5)
					.forEach(System.out::println);

			System.out.println();
			double sumLogan = list.stream()
					.filter(s -> "Logan".equals(s.getSeller()) && (s.getMonth() == 1 || s.getMonth() == 7))
					.mapToDouble(Sale::getTotal).sum();

			System.out.printf(Locale.US, "Valor total vendido pelo vendedor Logan nos meses 1 e 7 = %.2f%n", sumLogan);

		} catch (IOException e) {
			System.out.println("Erro: " + path + " (" + e.getMessage() + ")");
		} finally {
			sc.close();
		}
	}

	private static void parseLine(String line, List<Sale> list) {
		if (line == null || line.trim().isEmpty()) {
			return;
		}
		String[] fields = line.split(",\\s*");
		if (fields.length < 5) {
			System.err.println("Linha ignorada (campos insuficientes): " + line);
			return;
		}
		try {
			Integer month = Integer.valueOf(fields[0].trim());
			Integer year = Integer.valueOf(fields[1].trim());
			String seller = fields[2].trim();
			Integer items = Integer.valueOf(fields[3].trim());
			Double total = Double.valueOf(fields[4].trim());

			list.add(new Sale(month, year, seller, items, total));
		} catch (NumberFormatException ex) {
			System.err.println("Linha ignorada (formato inválido): " + line);
		}
	}
}
