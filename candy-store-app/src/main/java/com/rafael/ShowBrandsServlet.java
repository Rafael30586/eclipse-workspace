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
import com.rafael.dto.BrandDto;

public class ShowBrandsServlet extends HttpServlet {
	
    public ShowBrandsServlet() {
        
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
		
		String nameFragment = request.getParameter("name-fragment");
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		// Integer standing = Integer.valueOf(request.getParameter("standing"));
		
		Boolean standing = Boolean.valueOf(request.getParameter("standing"));
		Boolean orderedByName = Boolean.valueOf(request.getParameter("ordered-by-name"));
		String getAllBrandsString = "";
		
		if(standing) {
			if(nameFragment==null) {
				getAllBrandsString = "SELECT * FROM brands WHERE standing = True ORDER BY id";
			}
			if(nameFragment!=null) {
				getAllBrandsString = "SELECT * FROM brands WHERE standing = True AND brand_name LIKE ? ORDER BY id";
			}
			
		}else if(!standing) {
			getAllBrandsString = "SELECT * FROM brands WHERE standing = False ORDER BY id";
		}else if(standing == null){
			response.setStatus(400);
		}
		
		if(orderedByName && standing) {
			getAllBrandsString = "SELECT * FROM brands WHERE standing = True ORDER BY brand_name";
		}
		
		LinkedList<BrandDto> brandList = new LinkedList<BrandDto>();
		
		try {
			connection.setAutoCommit(true);
			
			PreparedStatement preparedStatement = connection.prepareStatement(getAllBrandsString);
		    if(nameFragment!=null && standing) {
		    	preparedStatement.setString(1, nameFragment+"%");
		    }
			ResultSet allBrandsResultSet = preparedStatement.executeQuery();
			
			// allBrandsResultSet.next();
			BrandDto brandDataForwarder;
			while(allBrandsResultSet.next()) {
				brandDataForwarder = new BrandDto(allBrandsResultSet.getLong(1),allBrandsResultSet.getString(2));
				brandList.add(brandDataForwarder);
			}
			
			ObjectMapper mapper = new ObjectMapper();
			
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			
			mapper.writeValue(response.getWriter(), brandList);
			
		} catch (SQLException e) {
			
		}
		
	}


	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
	}

}
