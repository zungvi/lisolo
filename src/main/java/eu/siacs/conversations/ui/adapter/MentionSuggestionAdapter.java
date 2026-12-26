package eu.siacs.conversations.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import eu.siacs.conversations.R;
import eu.siacs.conversations.databinding.ItemMentionSuggestionBinding;
import eu.siacs.conversations.entities.MucOptions;
import eu.siacs.conversations.ui.util.AvatarWorkerTask;
import java.util.ArrayList;
import java.util.List;

public final class MentionSuggestionAdapter
        extends RecyclerView.Adapter<MentionSuggestionAdapter.ViewHolder> {

    private final List<MucOptions.User> users = new ArrayList<>();
    private final OnUserClickListener onUserClickListener;

    public MentionSuggestionAdapter(final OnUserClickListener onUserClickListener) {
        this.onUserClickListener = onUserClickListener;
    }

    public void submitList(final List<MucOptions.User> users) {
        this.users.clear();
        this.users.addAll(users);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(
                ItemMentionSuggestionBinding.inflate(
                        LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final MucOptions.User user = users.get(position);
        final String nickname = user.resource();
        final String displayName = user.getDisplayName();
        AvatarWorkerTask.loadAvatar(user, holder.binding.avatar, R.dimen.avatar);
        holder.binding.nickname.setText("@" + nickname);
        if (nickname.equals(displayName)) {
            holder.binding.displayName.setVisibility(View.GONE);
        } else {
            holder.binding.displayName.setVisibility(View.VISIBLE);
            holder.binding.displayName.setText(displayName);
        }
        final String contentDescription =
                nickname.equals(displayName)
                        ? "@" + nickname
                        : holder.binding
                                .getRoot()
                                .getContext()
                                .getString(
                                        R.string.mention_suggestion_accessibility,
                                        nickname,
                                        displayName);
        holder.binding.getRoot().setContentDescription(contentDescription);
        holder.binding.getRoot().setOnClickListener(v -> onUserClickListener.onUserClick(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public MucOptions.User getFirstUser() {
        return users.isEmpty() ? null : users.get(0);
    }

    public interface OnUserClickListener {
        void onUserClick(MucOptions.User user);
    }

    public static final class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemMentionSuggestionBinding binding;

        private ViewHolder(final ItemMentionSuggestionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
