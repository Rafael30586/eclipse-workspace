package com.rafael;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class NewProductServlet extends HttpServlet {

    public NewProductServlet() {
        super();
        
    }

	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		
		String productName = request.getParameter("name");
		String flavour = request.getParameter("flavour");
		String measurement = request.getParameter("measurement"); 
		long productTypeId = Long.valueOf(request.getParameter("product-type-id"));
		long brandId = Long.valueOf(request.getParameter("brand-id"));
		
		if(flavour == null || flavour.isBlank()) flavour = "-";
		
        ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String insertNewProductString = "INSERT INTO products(product_name, flavour, product_type_id, measurement, stock, quantity_sold, brand_id) VALUES(?, ?, ?, ?, ?, ?, ?)";
		
		try {
			connection.setAutoCommit(true);
			
			PreparedStatement preparedStatement = connection.prepareStatement(insertNewProductString);
			preparedStatement.setString(1, productName);
			preparedStatement.setString(2, flavour);
			preparedStatement.setLong(3, productTypeId);
			preparedStatement.setString(4, measurement);
			preparedStatement.setInt(5, 0);
			preparedStatement.setLong(6, 0L);
			preparedStatement.setLong(7, brandId);
			preparedStatement.executeUpdate();
		
			
		} catch (SQLException e) {
			
			e.printStackTrace();
		}
		
	}
	
	public void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		Integer definitive = Integer.valueOf(request.getParameter("definitive"));
		Long productId = Long.valueOf(request.getParameter("product-id"));
		
		if((definitive != 0 && definitive != 1) || definitive == null || productId == null) {
			return;
		}
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String deleteProductString = "";
		PreparedStatement preparedStatement;
		
		if(definitive == 0) {
			deleteProductString = "UPDATE products SET standing = False WHERE id = ?";
		}

		if(definitive == 1) {
			deleteProductString = "DELETE FROM products WHERE id = ?";
		}
		
		try {
			connection.setAutoCommit(true);
			preparedStatement = connection.prepareStatement(deleteProductString);
			preparedStatement.setLong(1, productId);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}
