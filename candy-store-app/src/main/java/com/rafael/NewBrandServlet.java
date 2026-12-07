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
import java.sql.SQLException;


public class NewBrandServlet extends HttpServlet {
	
    public NewBrandServlet() {
        super();
        
    }

	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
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
		
		
		String brandName = request.getParameter("brand-name");
		
		if(brandName.isBlank()) {
			return;
		}
		
		String insertNewBrandString = "INSERT INTO brands(brand_name) VALUES(?)";
		
		ServletContext context = request.getServletContext();
		
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		
		try {
			connection.setAutoCommit(false);
			
			PreparedStatement insertNewBrandStatement = connection.prepareStatement(insertNewBrandString);
			insertNewBrandStatement.setString(1,brandName);
			insertNewBrandStatement.executeUpdate();
			
			connection.commit();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		Integer definitive = Integer.valueOf(request.getParameter("definitive"));
		Long brandId = Long.valueOf(request.getParameter("brand-id"));
		
		if((definitive != 0 && definitive != 1) || definitive == null || brandId == null) {
			return;
		}
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String deleteBrandString = "";
		PreparedStatement preparedStatement;
		
		if(definitive == 0) {
			deleteBrandString = "UPDATE brands SET standing = False WHERE id = ?";
		}

		if(definitive == 1) {
			deleteBrandString = "DELETE FROM brands WHERE id = ?";
		}
		
		try {
			connection.setAutoCommit(true);
			preparedStatement = connection.prepareStatement(deleteBrandString);
			preparedStatement.setLong(1, brandId);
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
		
		Long brandId = Long.valueOf(request.getParameter("brand-id"));
		String newName = request.getParameter("new-name");
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String editBrandString = "UPDATE brands SET brand_name = ? WHERE id = ?";
		
		try {
			PreparedStatement preparedStatement = connection.prepareStatement(editBrandString);
			connection.setAutoCommit(true);
			
			preparedStatement.setString(1, newName);
			preparedStatement.setLong(2, brandId);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			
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
		doPut(request,response);
	}

}
