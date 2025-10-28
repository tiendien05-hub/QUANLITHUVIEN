package com.example.quanlithuvien;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ThuThuAdapter extends RecyclerView.Adapter<ThuThuAdapter.VH> {

    public interface OnAction { void onDelete(TaiKhoan tk); }

    private final List<TaiKhoan> data = new ArrayList<>();
    private final OnAction action;

    public ThuThuAdapter(OnAction action) { this.action = action; }

    public void submit(List<TaiKhoan> items){
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int vType) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_thuthu, p, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        TaiKhoan tk = data.get(pos);

        h.tvUser.setText(tk.getTenDangNhap());
        h.tvName.setText(tk.getHoTen() != null ? tk.getHoTen() : "");

        // ✨ Hiển thị vai trò theo DB, không hard-code
        h.tvRole.setText(toRoleLabel(tk.getVaiTro()));

        h.btnDel.setOnClickListener(v -> {
            if (action != null) action.onDelete(tk);
        });
    }

    @Override public int getItemCount(){ return data.size(); }

    /** Map mã vai trò -> nhãn tiếng Việt */
    private String toRoleLabel(String r){
        if (r == null) return "";
        if (r.equalsIgnoreCase("THUTHU")) return "THỦ THƯ";
        if (r.equalsIgnoreCase("DOCGIA")) return "ĐỘC GIẢ";
        if (r.equalsIgnoreCase("ADMIN"))  return "ADMIN";
        return r.toUpperCase();
    }

    static class VH extends RecyclerView.ViewHolder{
        TextView tvUser, tvName, tvRole;
        ImageButton btnDel;
        VH(@NonNull View v){
            super(v);
            tvUser = v.findViewById(R.id.tvUsername);
            tvName = v.findViewById(R.id.tvHoTen);
            tvRole = v.findViewById(R.id.tvVaiTro);
            btnDel = v.findViewById(R.id.btnDelete);
        }
    }
}
