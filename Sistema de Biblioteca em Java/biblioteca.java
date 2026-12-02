import java.util.ArrayList;
import java.util.Scanner;
import java.lang.Long;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class biblioteca {
	// helpers / auxilio
	static enum ReturnTypes {
		INT,
		STRING,
		LONG
	}

	static class ReturnObject {
		int INT;
		String STRING;
		Long LONG;
	}


	static void clear() {

		for (int i = 0; i < 50; ++i) System.out.println();
	}


	static ReturnObject ask(String question, Scanner sc, ReturnTypes t) {
		System.out.println(question);
		ReturnObject ro = new ReturnObject();
		switch(t) {
			case INT:
				while (true) {
					try {
						ro.INT = Integer.parseInt(sc.nextLine().strip());
						break;
					} catch (NumberFormatException e) {
						System.out.println("Número inválido. Digite um número inteiro.");
						System.out.println(question);
					}
				}
				break;
			case STRING:
				ro.STRING = sc.nextLine();
				break;
			case LONG:
				while (true) {
					try {
						ro.LONG = Long.parseLong(sc.nextLine().strip());
						break;
					} catch (NumberFormatException e) {
						System.out.println("Número inválido. Digite um número inteiro.");
						System.out.println(question);
					}
				}
				break;
		}

		return ro;
	}


	static String requireText(String value, String field) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(field + " não pode ficar vazio.");
		}

		return value.strip();
	}


	static int parseYear(String value) {
		try {
			return Integer.parseInt(value.strip());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Ano inválido. Digite um número inteiro.");
		}
	}
	// fim dos helpers


	abstract static class ItemBiblioteca {
		private Long ID;
		private String Title;
		private String Author;
		private Integer Year;


		public abstract double calculateFine(int overdueDays);


		public Long getID() { return ID; }


		public void setID(Long value) {
			if (value == null || value <= 0) throw new IllegalArgumentException("ID deve ser positivo.");

			ID = value;
		}


		public String getTitle() { return Title; }


		public void setTitle(String value) {
			Title = requireText(value, "Título");
		}


		public String getAuthor() { return Author; }


		public void setAuthor(String value) {
			String author = requireText(value, "Autor");
			for (int i = 0; i < author.length(); ++i) {
				if (Character.isDigit(author.charAt(i))) {
					throw new IllegalArgumentException("Autor não pode conter números.");
				}
			}

			Author = author;
		}


		public Integer getYear() { return Year; }


		public void setYear(Integer value) {
			if (value == null || value <= 0) throw new IllegalArgumentException("Ano deve ser positivo.");

			Year = value;
		}
	}

	static class Livro extends ItemBiblioteca {
		private String ISBN;
		private String Category;


		public String getISBN() { return ISBN; }


		public void setISBN(String value) {
			ISBN = requireText(value, "ISBN");
		}


		public String getCategory() { return Category; }


		public void setCategory(String value) {
			Category = requireText(value, "Categoria");
		}


		public String toString() {
			String tempString = "";
			tempString += "ID: " + getID() + "\n";
			tempString += "ISBN: " + getISBN() + "\n";
			tempString += "Título: " + getTitle() + "\n";
			tempString += "Autor: " + getAuthor() + "\n";
			tempString += "Ano: " + getYear() + "\n";
			tempString += "Categoria: " + getCategory();

			return tempString;
		}


		@Override
		public double calculateFine(int overdueDays) {
			if (overdueDays <= 0) return 0;

			return overdueDays * 1.50;
		}


		public String toStringInline() {
			String tempString = "";
			tempString += "ID/ISBN: '" + getID() + "/" + getISBN() + "' - ";
			tempString += "Título: " + getTitle() + " - ";
			tempString += "Autor: " + getAuthor() + " - ";
			tempString += "Ano: " + getYear() + " - ";
			tempString += "Categoria: " + getCategory();

			return tempString;
		}
	}

	static class Emprestimo {
		private Livro Book;
		private String Borrower;
		private LocalDate BorrowDate;
		private LocalDate DueDate;
		private LocalDate ReturnDate;


		public Emprestimo(Livro book) {
			Book = book;
			BorrowDate = LocalDate.now();
		}


		public Livro getBook() { return Book; }


		public String getBorrower() { return Borrower; }


		public void setBorrower(String value) {
			Borrower = requireText(value, "Responsável");
		}


		public LocalDate getBorrowDate() { return BorrowDate; }


		public LocalDate getDueDate() { return DueDate; }


		public void setLoanDays(String value) {
			int days;
			try {
				days = Integer.parseInt(value.strip());
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("Prazo inválido. Digite um número inteiro de dias.");
			}

			if (days <= 0) {
				throw new IllegalArgumentException("O prazo deve ser maior que zero.");
			}

			DueDate = BorrowDate.plusDays(days);
		}


		public LocalDate getReturnDate() { return ReturnDate; }


		public void finish() {
			if (ReturnDate != null) throw new IllegalArgumentException("Empréstimo já devolvido.");

			ReturnDate = LocalDate.now();
		}
	}

	static ArrayList<Emprestimo> Loans = new ArrayList<Emprestimo>();
	static ArrayList<String> Categories = new ArrayList<String>();
	static ArrayList<Livro> Collection = new ArrayList<Livro>();
	static String[] menuItems = {
		"0 - Cadastrar novo livro",
		"1 - Alterar cadastro de um livro",
		"2 - Pesquisar livros no acervo",
		"3 - Excluir livro",
		"4 - Listar acervo",
		"5 - Emprestar livro",
		"6 - Devolver livro",
		"7 - Sair"
	};


	public static void main(String []args) {
		Boolean isRunning = true;
		Scanner sc = new Scanner(System.in);

		while(isRunning) {
			if (ShowMenu(sc)) {
				isRunning = false;
			}
		}

		sc.close();
	}


	static Boolean ShowMenu(Scanner sc) {
		clear();

		for (String item : menuItems) {
			System.out.println(item);
		}

		Integer choice = ask("\nEscreva um numero correspondente a função desejada e aperte enter", sc, ReturnTypes.INT).INT;
		clear();
		switch (choice) {
			case 0:
				registerBook(sc);
				break;
			case 1:
				changeBook(sc);
				break;
			case 2:
				searchBook(sc);
				break;
			case 3:
				deleteBook(sc);
				break;
			case 4:
				listCollection(sc);
				break;
			case 5:
				borrowBook(sc);
				break;
			case 6:
				returnBook(sc);
				break;
			case 7:
				return true;
			default:
				break;
		}

		return false;
	}


	static void registerBook(Scanner sc) {
		Livro book = new Livro();

		long nextID = 1;

		for (Livro item : Collection) {
			if (item.getID() >= nextID) {
				nextID = item.getID() + 1;
			}
		}

		book.setID(nextID);

		clear();
		while (true) {
			String value = ask("Digite o ISBN do Livro:", sc, ReturnTypes.STRING).STRING;

			try {
				book.setISBN(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		clear();
		while (true) {
			String value = ask("Digite o título do Livro:", sc, ReturnTypes.STRING).STRING;

			try {
				book.setTitle(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		clear();
		while (true) {
			String value = ask("Digite o nome do autor do Livro:", sc, ReturnTypes.STRING).STRING;

			try {
				book.setAuthor(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		clear();
		while (true) {
			String value = ask("Digite o ano de lançamento do Livro:", sc, ReturnTypes.STRING).STRING;

			try {
				book.setYear(parseYear(value));
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		clear();

		System.out.println("Listando categorias registradas: (Escreva uma nova para adicionar)\n");

		for (String category : Categories) {
			System.out.println(category);
		}

		while (true) {
			String value = ask("Digite a categoria do Livro:", sc, ReturnTypes.STRING).STRING;

			try {
				book.setCategory(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		clear();

		System.out.println("Cadastrando livro:\n\n" + book.toString());

		Boolean continuar = ask("Confirmar cadastro? (Sim/Não)", sc, ReturnTypes.STRING).STRING.toLowerCase().equals("sim");
		clear();
		if (!continuar) {
			return;
		}

		if (!Categories.contains(book.getCategory())) {
			Categories.add(book.getCategory());
		}

		Collection.add(book);
		System.out.println("Livro cadastrado.");
		ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
		clear();
	}


	static void changeBook(Scanner sc) {
		Integer choice = ask("Pesquisar por:\n0 - ID\n1 - ISBN\nDigite o número da opção e pressione Enter", sc, ReturnTypes.INT).INT;
		clear();
		String tempSearch;
		Livro searchResult = null;
		switch (choice) {
			case 0:
				long id;

				while (true) {
					id = ask("Escreva o ID a pesquisar:", sc, ReturnTypes.LONG).LONG;
					clear();

					if (id > 0) break;

					System.out.println("ID inválido. Digite um número inteiro positivo.");
				}

				for (Livro book : Collection) {
					if (book.getID() == id) {
						searchResult = book;
						break;
					}
				}

				break;
			case 1:
				tempSearch = ask("Escreva o ISBN a pesquisar:", sc, ReturnTypes.STRING).STRING;
				clear();

				for (Livro book : Collection) {
					if (book.getISBN().equals(tempSearch)) {
						searchResult = book;
						break;
					}
				}

				break;
			default:
				System.out.println("Opção inválida");
				ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
				clear();
				return;
		}

		if (searchResult == null) {
			System.out.println("Livro não encontrado.");
			ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
			clear();
			return;
		}

		System.out.println("Livro a mudar:");
		System.out.println(searchResult.toString());

		Boolean continuar = ask("Mudar Livro? (Sim/Não)", sc, ReturnTypes.STRING).STRING.toLowerCase().equals("sim");
		clear();
		if (!continuar) {
			return;
		}

		while (true) {
			String value = ask("Novo ISBN (atual: " + searchResult.getISBN() + "). Enter para manter:", sc, ReturnTypes.STRING).STRING;

			if (value.isEmpty()) {
				clear();
				break;
			}

			try {
				searchResult.setISBN(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		while (true) {
			String value = ask("Novo título (atual: " + searchResult.getTitle() + "). Enter para manter:", sc, ReturnTypes.STRING).STRING;

			if (value.isEmpty()) {
				clear();
				break;
			}

			try {
				searchResult.setTitle(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		while (true) {
			String value = ask("Novo autor (atual: " + searchResult.getAuthor() + "). Enter para manter:", sc, ReturnTypes.STRING).STRING;

			if (value.isEmpty()) {
				clear();
				break;
			}

			try {
				searchResult.setAuthor(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		while (true) {
			String value = ask("Novo ano (atual: " + searchResult.getYear() + "). Enter para manter:", sc, ReturnTypes.STRING).STRING;

			if (value.isEmpty()) {
				clear();
				break;
			}

			try {
				searchResult.setYear(parseYear(value));
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		System.out.println("Categorias já cadastradas:");

		for (String category : Categories) {
			System.out.println(category);
		}

		while (true) {
			String value = ask("Nova categoria (atual: " + searchResult.getCategory() + "). Enter para manter:", sc, ReturnTypes.STRING).STRING;

			if (value.isEmpty()) {
				clear();
				break;
			}

			try {
				searchResult.setCategory(value);
				clear();
				break;
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}

		if (!Categories.contains(searchResult.getCategory())) {
			Categories.add(searchResult.getCategory());
		}

		System.out.println("Livro atualizado:\n" + searchResult.toString());
		ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
		clear();
	}


	static void searchBook(Scanner sc) {
		String choice = ask("Pesquisar por:\n0 - ISBN\n1 - Título\n2 - Autor\nDigite o número da opção e pressione Enter", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		String field;
		switch (choice) {
			case "0": field = "ISBN"; break;
			case "1": field = "título"; break;
			case "2": field = "autor"; break;
			default:
				System.out.println("Opção inválida.");
				ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
				clear();
				return;
		}

		String search = ask("Escreva o " + field + " a pesquisar:", sc, ReturnTypes.STRING).STRING.strip();
		clear();

		boolean found = false;

		for (Livro book : Collection) {
			String value;
			switch (choice) {
				case "0": value = book.getISBN(); break;
				case "1": value = book.getTitle(); break;
				default: value = book.getAuthor(); break;
			}

			if (value.equalsIgnoreCase(search)) {
				System.out.println(book.toString() + "\n");
				found = true;
			}
		}

		if (!found) {
			System.out.println("Livro não encontrado.");
		}

		ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
		clear();
	}


	static void deleteBook(Scanner sc) {
		String choice = ask("Excluir por:\n0 - ID\n1 - ISBN\nDigite o número da opção e pressione Enter", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		if (!choice.equals("0") && !choice.equals("1")) {
			System.out.println("Opção inválida.");
			ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
			clear();
			return;
		}

		String field = choice.equals("0") ? "ID" : "ISBN";
		String search = ask("Escreva o " + field + " a excluir:", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		Long id = null;
		if (choice.equals("0")) {
			try {
				id = Long.parseLong(search);
				if (id <= 0) throw new NumberFormatException();
			} catch (NumberFormatException e) {
				System.out.println("ID inválido. Digite um número inteiro positivo.");
				ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
				clear();
				return;
			}
		}

		Livro searchResult = null;

		for (Livro book : Collection) {
			if (choice.equals("0") ? book.getID().equals(id) : book.getISBN().equals(search)) {
				searchResult = book;
				break;
			}
		}

		if (searchResult == null) {
			System.out.println("Livro não encontrado.");
		} else {
			boolean borrowed = false;

			for (Emprestimo loan : Loans) {
				if (loan.getBook() == searchResult && loan.getReturnDate() == null) {
					borrowed = true;
					break;
				}
			}

			if (borrowed) {
				System.out.println("Não é possível excluir um livro emprestado. Registre a devolução primeiro.");
				ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
				clear();
				return;
			}

			System.out.println("Livro a excluir:\n" + searchResult.toString());

			String confirmation = ask("Confirmar exclusão? (Sim/Não)", sc, ReturnTypes.STRING).STRING.strip();
			clear();
			if (confirmation.equalsIgnoreCase("sim")) {
				Collection.remove(searchResult);
				System.out.println("Livro excluído.");
			} else {
				System.out.println("Exclusão cancelada.");
			}
		}

		ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
		clear();
	}


	static void listCollection(Scanner sc) {
		clear();
		System.out.println("Livros disponíveis:\n");
		boolean found = false;

		for (Livro book : Collection) {
			boolean borrowed = false;

			for (Emprestimo loan : Loans) {
				if (loan.getBook() == book && loan.getReturnDate() == null) {
					borrowed = true;
					break;
				}
			}

			if (!borrowed) {
				System.out.println(book.toStringInline());
				found = true;
			}
		}

		if (!found) System.out.println("Nenhum livro disponível.");

		System.out.println("\nLivros emprestados:\n");
		found = false;

		for (Livro book : Collection) {
			Emprestimo loan = null;

			for (Emprestimo item : Loans) {
				if (item.getBook() == book && item.getReturnDate() == null) {
					loan = item;
					break;
				}
			}

			if (loan != null) {
				System.out.println(book.toStringInline());
				System.out.println("Responsável: " + loan.getBorrower() + " - Empréstimo: " + loan.getBorrowDate() + " - Devolução prevista: " + loan.getDueDate());
				found = true;
			}
		}

		if (!found) System.out.println("Nenhum livro emprestado.");
		ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
		clear();
	}


	static void borrowBook(Scanner sc) {
		String choice = ask("Procurar por:\n0 - ID\n1 - ISBN\nDigite o número da opção e pressione Enter", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		if (!choice.equals("0") && !choice.equals("1")) {
			System.out.println("Opção inválida.");
			ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
			clear();
			return;
		}

		String field = choice.equals("0") ? "ID" : "ISBN";
		String search = ask("Escreva o " + field + " do livro:", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		if (choice.equals("1")) {
			boolean found = false;

			for (Livro book : Collection) {
				if (book.getISBN().equals(search)) {
					System.out.println(book.toStringInline());
					found = true;
				}
			}

			if (!found) {
				System.out.println("Livro não encontrado.");
				ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
				clear();
				return;
			}
		}

		String selectedID = choice.equals("0") ? search : ask("Digite o ID do exemplar:", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		Long id = null;
		try {
			id = Long.parseLong(selectedID);
			if (id <= 0) throw new NumberFormatException();
		} catch (NumberFormatException e) {
			System.out.println("ID inválido. Digite um número inteiro positivo.");
			ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
			clear();
			return;
		}

		Livro searchResult = null;

		for (Livro book : Collection) {
			if (book.getID().equals(id) && (choice.equals("0") || book.getISBN().equals(search))) {
				searchResult = book;
				break;
			}
		}

		if (searchResult == null) {
			System.out.println("Livro não encontrado.");
		}

		Livro book = searchResult;
		if (book != null) {
			boolean borrowed = false;

			for (Emprestimo loan : Loans) {
				if (loan.getBook() == book && loan.getReturnDate() == null) {
					borrowed = true;
					break;
				}
			}

			if (borrowed) {
				System.out.println("Este exemplar já está emprestado.");
			} else {
				System.out.println("Livro a emprestar:\n" + book.toString());

				Emprestimo loan = new Emprestimo(book);
				while (true) {
					String value = ask("Digite o nome do responsável:", sc, ReturnTypes.STRING).STRING;

					try {
						loan.setBorrower(value);
						clear();
						break;
					} catch (IllegalArgumentException e) {
						System.out.println(e.getMessage());
					}
				}
				System.out.println("Livro a emprestar:\n" + book.toString());
				System.out.println("Responsável: " + loan.getBorrower());

				while (true) {
					String value = ask("Por quantos dias deseja emprestar o livro?", sc, ReturnTypes.STRING).STRING;

					try {
						loan.setLoanDays(value);
						clear();
						break;
					} catch (IllegalArgumentException e) {
						System.out.println(e.getMessage());
					}
				}

				System.out.println("Livro a emprestar:\n" + book.toString());
				System.out.println("Responsável: " + loan.getBorrower() + " - Devolução prevista: " + loan.getDueDate());

				String confirmation = ask("Confirmar empréstimo? (Sim/Não)", sc, ReturnTypes.STRING).STRING.strip();
				clear();
				if (confirmation.equalsIgnoreCase("sim")) {
					Loans.add(loan);
					System.out.println("Empréstimo registrado.");
				} else {
					System.out.println("Empréstimo cancelado.");
				}
			}
		}

		ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
		clear();
	}


	static void returnBook(Scanner sc) {
		String choice = ask("Procurar por:\n0 - ID\n1 - ISBN\nDigite o número da opção e pressione Enter", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		if (!choice.equals("0") && !choice.equals("1")) {
			System.out.println("Opção inválida.");
			ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
			clear();
			return;
		}

		String field = choice.equals("0") ? "ID" : "ISBN";
		String search = ask("Escreva o " + field + " do livro:", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		if (choice.equals("1")) {
			boolean found = false;

			for (Livro book : Collection) {
				if (book.getISBN().equals(search)) {
					System.out.println(book.toStringInline());
					found = true;
				}
			}

			if (!found) {
				System.out.println("Livro não encontrado.");
				ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
				clear();
				return;
			}
		}

		String selectedID = choice.equals("0") ? search : ask("Digite o ID do exemplar:", sc, ReturnTypes.STRING).STRING.strip();
		clear();
		Long id = null;
		try {
			id = Long.parseLong(selectedID);
			if (id <= 0) throw new NumberFormatException();
		} catch (NumberFormatException e) {
			System.out.println("ID inválido. Digite um número inteiro positivo.");
			ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
			clear();
			return;
		}

		Livro searchResult = null;

		for (Livro book : Collection) {
			if (book.getID().equals(id) && (choice.equals("0") || book.getISBN().equals(search))) {
				searchResult = book;
				break;
			}
		}

		if (searchResult == null) {
			System.out.println("Livro não encontrado.");
		}

		Livro book = searchResult;
		if (book != null) {
			Emprestimo loan = null;

			for (Emprestimo item : Loans) {
				if (item.getBook() == book && item.getReturnDate() == null) {
					loan = item;
					break;
				}
			}

			if (loan == null) {
				System.out.println("Este exemplar não está emprestado.");
			} else {
				System.out.println("Livro a devolver:\n" + book.toString());
				System.out.println("Responsável: " + loan.getBorrower() + " - Devolução prevista: " + loan.getDueDate());

				int overdueDays = (int) ChronoUnit.DAYS.between(loan.getDueDate(), LocalDate.now());
				ItemBiblioteca item = book;
				double fine = item.calculateFine(overdueDays);

				System.out.printf(Locale.forLanguageTag("pt-BR"), "Multa: R$ %.2f%n", fine);

				String confirmation = ask("Confirmar devolução? (Sim/Não)", sc, ReturnTypes.STRING).STRING.strip();
				clear();
				if (confirmation.equalsIgnoreCase("sim")) {
					loan.finish();
					System.out.println("Devolução registrada em " + loan.getReturnDate() + ".");
					System.out.printf(Locale.forLanguageTag("pt-BR"), "Multa: R$ %.2f%n", fine);
				} else {
					System.out.println("Devolução cancelada.");
				}
			}
		}

		ask("\nVoltar? (Enter)", sc, ReturnTypes.STRING);
		clear();
	}
}

