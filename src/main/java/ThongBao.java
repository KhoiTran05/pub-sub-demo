import com.google.gson.Gson;

public record ThongBao(String maThongBao, String maSV, String maMon, int soTinChi) {

    private static final Gson GSON = new Gson();

    public ThongBao {
        if (maThongBao == null || maSV == null || maMon == null || soTinChi <= 0) {
            throw new IllegalArgumentException("Thông báo thiếu thông tin hoặc số tín chỉ không hợp lệ");
        }
    }

    String toJson() {
        return GSON.toJson(this);
    }

    static ThongBao tuJson(String json) {
        ThongBao tb = GSON.fromJson(json, ThongBao.class);
        if (tb == null) {
            throw new IllegalArgumentException("Thông báo rỗng");
        }
        return tb;
    }
}
