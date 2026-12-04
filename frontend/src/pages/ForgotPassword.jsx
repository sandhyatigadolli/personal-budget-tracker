import React, { useState } from "react";
import {
  Box,
  TextField,
  Button,
  Typography,
  Alert
} from "@mui/material";
import { useNavigate, useSearchParams } from "react-router-dom";
import api from "../services/api";
import IconButton from "@mui/material/IconButton";
import InputAdornment from "@mui/material/InputAdornment";
import Visibility from "@mui/icons-material/Visibility";
import VisibilityOff from "@mui/icons-material/VisibilityOff";

export default function ForgotPassword() {

  const navigate = useNavigate();
  // Present only when the page is opened from a reset link
  const [params] = useSearchParams();
  const token = params.get("token");
  const [failed, setFailed] = useState(false);

  const [email, setEmail] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [message, setMessage] = useState("");
  const [showPassword, setShowPassword] = useState(false);

  const handleReset = async () => {
    try {
      const res = token
        ? await api.post("/auth/reset-password", { token, newPassword })
        : await api.post("/auth/forgot-password", { email });
      setFailed(false);
      setMessage(res.data.message);
      if (token) setTimeout(() => navigate("/login"), 1500);
    } catch (err) {
      setFailed(true);
      setMessage(err.response?.data?.message || "Server error. Please try again.");
    }
  };

  return (
  <Box
    sx={{
      minHeight: "100vh",
      backgroundColor: "#f5f5f5",
      display: "flex",
      alignItems: "center",
      justifyContent: "center",
      p: 2
    }}
  >
    <Box sx={{ width: "100%", maxWidth: 400, textAlign: "center" }}>

      <Typography
        variant="h3"
        component="h1"
        sx={{
          mb: 3,
          fontWeight: "bold",
          color: "#060606"
        }}
      >
        Personal Budget Tracker
      </Typography>

      <Box
        sx={{
          p: 3,
          backgroundColor: "#fff",
          borderRadius: 3,
          boxShadow: 3
        }}
      >
        <Typography
          variant="h5"
          sx={{
            fontWeight: 600,
            mb: 2
          }}
        >
          Reset Password
        </Typography>

        {message && (
          <Alert
            severity={failed ? "error" : "success"}
            sx={{ mb: 2 }}
          >
            {message}
          </Alert>
        )}

        {!token && <TextField
          label="Email Address"
          fullWidth
          size="small"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          sx={{ mb: 2 }}
        />}


       {token && <TextField
  label="New Password"
  type={showPassword ? "text" : "password"}
  fullWidth
  size="small"
  value={newPassword}
  onChange={(e) => setNewPassword(e.target.value)}
  sx={{ mb: 2 }}
  InputProps={{
    endAdornment: (
      <InputAdornment position="end">
        <IconButton onClick={() => setShowPassword(!showPassword)} edge="end" size="small">
          {showPassword ? <VisibilityOff /> : <Visibility />}
        </IconButton>
      </InputAdornment>
    )
  }}
/>}

        <Button
          variant="contained"
          fullWidth
          onClick={handleReset}
          sx={{
            backgroundColor: "#2979ff",
            py: 1.2,
            mb: 2,
            "&:hover": {
              backgroundColor: "#1565c0"
            }
          }}
        >
          {token ? "RESET PASSWORD" : "SEND RESET LINK"}
        </Button>

        <Typography variant="body2">
          Remember your password?{" "}
          <span
            style={{
              color: "purple",
              cursor: "pointer"
            }}
            onClick={() => navigate("/login")}
          >
            Login here
          </span>
        </Typography>

      </Box>
    </Box>
  </Box>
);
}