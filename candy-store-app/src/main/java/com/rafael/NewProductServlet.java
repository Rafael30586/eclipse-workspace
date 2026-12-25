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
import java.util.LinkedList;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rafael.dto.ProductDto;

public class NewProductServlet extends HttpServlet {

    public NewProductServlet() {
        super();
        
    }

	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		Boolean standing = Boolean.valueOf(request.getParameter("standing"));
		String criteria = request.getParameter("criteria");
		String fragment = request.getParameter("fragment");
		
		String getProductsString = "";
		
		if(standing && fragment == null) {
			getProductsString = """
					SELECT p.id, p.product_name, p.flavour, b.brand_name, c.type_name, p.measurement, pa.name, p.package_size 
					FROM brands b JOIN products p ON b.id = p.brand_id
					JOIN categorization c ON p.product_type_id = c.type_id
					JOIN packaging pa ON p.packaging_id = pa.id
					WHERE p.standing = True
					""";
		}else if(!standing) {
			getProductsString = """
					SELECT p.id, p.product_name, p.flavour, b.brand_name, c.type_name, p.measurement, pa.name, p.package_size  
					FROM brands b JOIN products p ON b.id = p.brand_id
					JOIN categorization c ON p.product_type_id = c.type_id
					JOIN packaging pa ON p.packaging_id = pa.id
					WHERE p.standing = False
					""";
		}else {
			getProductsString = """
					SELECT p.id, p.product_name, p.flavour, b.brand_name, c.type_name, p.measurement, pa.name, p.package_size  
					FROM brands b JOIN products p ON b.id = p.brand_id
					JOIN categorization c ON p.product_type_id = c.type_id
					JOIN packaging pa ON p.packaging_id = pa.id
					WHERE p.standing = True AND 
					"""+" "+criteria+" LIKE ?";
		}
		
		LinkedList<ProductDto> productList = new LinkedList<ProductDto>();
		
		try {
			connection.setAutoCommit(true);
			
			PreparedStatement preparedStatement = connection.prepareStatement(getProductsString);
			if(fragment != null) {
				preparedStatement.setString(1, fragment+"%");
			}
			ResultSet productsResultSet = preparedStatement.executeQuery();
			
			ProductDto productForwarder;
			
			while(productsResultSet.next()) {
				productForwarder = new ProductDto(productsResultSet.getLong(1),productsResultSet.getString(2),productsResultSet.getString(3),
						productsResultSet.getString(4), productsResultSet.getString(5), productsResultSet.getString(6),
						productsResultSet.getString(7), productsResultSet.getInt(8));
				productList.add(productForwarder);
			}
			
            ObjectMapper mapper = new ObjectMapper();
			
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			
			mapper.writeValue(response.getWriter(), productList);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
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
	
	public void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		String field = request.getParameter("field");
		Long productId = Long.valueOf(request.getParameter("product-id"));
		Boolean recoverProduct = Boolean.valueOf(request.getParameter("recover-product"));
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String updateProductString = "UPDATE products SET "+field+" = ? WHERE id = ?";
		
		if(recoverProduct) {
			updateProductString = "UPDATE products SET standing = True WHERE id = ?";
		}
		
		try {
			connection.setAutoCommit(true);
			PreparedStatement preparedStatement = connection.prepareStatement(updateProductString);
			String newValue = "";
			Long newLongValue = 0L;
			
			if(recoverProduct) {
				preparedStatement.setLong(1, productId);
			}else {
				if("product_name".equals(field) || "flavour".equals(field) || "measurement".equals(field)) {
					newValue = request.getParameter("new-value");
					preparedStatement.setString(1, newValue);
				}else if("product_type_id".equals(field) || "brand_id".equals(field)) {
					newLongValue = Long.valueOf(request.getParameter("new-value")); 
					preparedStatement.setLong(1, newLongValue);
				}
				preparedStatement.setLong(2, productId);
			}
			
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
			e.printStackTrace();
		}
	}
	
	public void doOptions(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		response.setStatus(HttpServletResponse.SC_OK);
	}

}
